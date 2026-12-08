#!/usr/bin/env python3
"""Generador de CRUD para fwk-base-root, usando el paquete `person` como plantilla.

El paquete raiz del proyecto (ej. `ec.com.smx.base`) NO esta hardcodeado: se detecta leyendo
los archivos ya existentes del proyecto (una *Entity.java, una *Vo.java, un *Controller.java),
para que el generador siga funcionando igual si el proyecto se clona con otro groupId/paquete.
Si el proyecto todavia no tiene ningun dominio (repo nuevo, sin `person`), usa --base-package /
--vo-package / --controller-package para indicarlo explicitamente.

Uso:
  python3 generate_crud.py --domain vehicle --sql-file /tmp/vehicle.sql --repo-root .
  python3 generate_crud.py --domain vehicle --sql "CREATE TABLE ... (...);" --repo-root .

No requiere dependencias externas (solo stdlib) para que se ejecute rápido y sin fricción.
"""

import argparse
import datetime
import re
import subprocess
import sys
from pathlib import Path

AUDIT_COLUMNS = {
    "COMPANY_CODE", "STATUS", "CREATED_BY", "CREATED_BY_USER", "CREATED_DATE",
    "LAST_MODIFIED_BY", "LAST_MODIFIED_BY_USER", "LAST_MODIFIED_DATE", "USER_ID",
    "CREATED_FROM_IP", "LAST_MODIFIED_FROM_IP", "UPDATED_FROM_IP", "VERSION", "LOCK_VERSION",
}

MODULES = ["fwk-base-client", "fwk-base-core", "fwk-base-vo", "fwk-base-services"]

PACKAGE_RE = re.compile(r"^\s*package\s+([\w.]+)\s*;", re.M)


# ---------------------------------------------------------------------------
# Deteccion del paquete raiz real del proyecto (nada hardcodeado a ec.com.smx.base)
# ---------------------------------------------------------------------------

def _first_package(paths):
    for p in paths:
        try:
            text = p.read_text(encoding="utf-8", errors="ignore")
        except OSError:
            continue
        m = PACKAGE_RE.search(text)
        if m:
            return m.group(1)
    return None


def detect_project_packages(repo_root: Path, overrides=None):
    overrides = overrides or {}

    client_root = repo_root / "fwk-base-client" / "src" / "main" / "java"
    vo_root = repo_root / "fwk-base-vo" / "src" / "main" / "java"
    services_root = repo_root / "fwk-base-services" / "src" / "main" / "java"

    entity_pkg = None
    if client_root.is_dir():
        entity_pkg = _first_package(sorted(client_root.rglob("*Entity.java")))

    base_package = overrides.get("base_package") or (
        ".".join(entity_pkg.split(".")[:-2]) if entity_pkg else None
    )
    if not base_package:
        raise ValueError(
            "No se pudo detectar el paquete raiz del proyecto: no se encontro ninguna *Entity.java "
            "bajo fwk-base-client/src/main/java. Indica --base-package ec.com.tu.paquete "
            "(y opcionalmente --vo-package / --controller-package) para continuar."
        )

    vo_pkg = None
    if vo_root.is_dir():
        vo_candidates = [p for p in vo_root.rglob("*Vo.java") if p.parent.name != "common"]
        vo_pkg = _first_package(sorted(vo_candidates))
    vo_base_package = overrides.get("vo_package") or (
        ".".join(vo_pkg.split(".")[:-1]) if vo_pkg else f"{base_package}.vo"
    )

    ctrl_pkg = None
    if services_root.is_dir():
        ctrl_candidates = [
            p for p in services_root.rglob("*Controller.java")
            if not p.name.endswith("ControllerV2.java")
        ]
        ctrl_pkg = _first_package(sorted(ctrl_candidates))
    controller_base_package = overrides.get("controller_package") or (
        ".".join(ctrl_pkg.split(".")[:-1]) if ctrl_pkg else f"{base_package}.controller"
    )

    return {
        "base_package": base_package,
        "vo_base_package": vo_base_package,
        "controller_base_package": controller_base_package,
    }


def find_base_configuration(repo_root: Path):
    core_root = repo_root / "fwk-base-core" / "src" / "main" / "java"
    if not core_root.is_dir():
        return None
    for p in core_root.rglob("*.java"):
        try:
            text = p.read_text(encoding="utf-8", errors="ignore")
        except OSError:
            continue
        if "@EntityScan" in text and "@EnableJpaRepositories" in text:
            return p
    return None


def detect_context_path(repo_root: Path) -> str:
    """Detecta el server.servlet.context-path real del proyecto (ej. '/baseServices')."""
    services_test_root = repo_root / "fwk-base-services" / "src" / "test" / "java"
    if services_test_root.is_dir():
        for p in services_test_root.rglob("*ControllerTest.java"):
            try:
                text = p.read_text(encoding="utf-8", errors="ignore")
            except OSError:
                continue
            m = re.search(r'\.contextPath\("([^"]*)"\)', text)
            if m:
                return m.group(1)

    yaml_path = repo_root / "fwk-base-services" / "src" / "main" / "resources" / "application.yaml"
    if yaml_path.is_file():
        text = yaml_path.read_text(encoding="utf-8", errors="ignore")
        m = re.search(r"context-path:\s*(\S+)", text)
        if m:
            return m.group(1).strip()

    return ""


def detect_author(repo_root: Path) -> str:
    """Usa el nombre configurado en git (user.name) para firmar el javadoc generado."""
    try:
        result = subprocess.run(
            ["git", "config", "user.name"],
            cwd=str(repo_root), capture_output=True, text=True, timeout=5,
        )
        name = result.stdout.strip()
        if result.returncode == 0 and name:
            return name
    except OSError:
        pass
    return "core-crud"


# ---------------------------------------------------------------------------
# Utilidades de nombres
# ---------------------------------------------------------------------------

def normalize_domain(raw):
    tokens = re.findall(r"[A-Za-z][a-z0-9]*", raw)
    if not tokens:
        raise ValueError(f"Nombre de dominio invalido: {raw!r}")
    package = "".join(t.lower() for t in tokens)
    domain_class = "".join(t.capitalize() for t in tokens)
    var = tokens[0].lower() + "".join(t.capitalize() for t in tokens[1:])
    return package, domain_class, var


def to_camel(col_name):
    parts = [p for p in col_name.lower().split("_") if p]
    if not parts:
        return col_name.lower()
    return parts[0] + "".join(p.capitalize() for p in parts[1:])


def capitalize_field(field):
    return field[0].upper() + field[1:]


def pluralize(word):
    w = word.lower()
    if w.endswith(("s", "x", "z", "ch", "sh")):
        return w + "es"
    if w.endswith("y") and len(w) > 1 and w[-2] not in "aeiou":
        return w[:-1] + "ies"
    return w + "s"


# ---------------------------------------------------------------------------
# Parser de CREATE TABLE (best-effort, sin dependencias)
# ---------------------------------------------------------------------------

def strip_comments(sql):
    sql = re.sub(r"--[^\n]*", "", sql)
    sql = re.sub(r"/\*.*?\*/", "", sql, flags=re.S)
    return sql


def split_top_level(s, sep=","):
    parts, depth, current = [], 0, []
    for ch in s:
        if ch == "(":
            depth += 1
            current.append(ch)
        elif ch == ")":
            depth -= 1
            current.append(ch)
        elif ch == sep and depth == 0:
            parts.append("".join(current))
            current = []
        else:
            current.append(ch)
    if current:
        parts.append("".join(current))
    return [p.strip() for p in parts if p.strip()]


COLUMN_RE = re.compile(
    r'^["\[`]?(?P<name>[A-Za-z_][A-Za-z0-9_]*)["\]`]?\s+'
    r"(?P<type>[A-Za-z][A-Za-z0-9_]*)\s*(?:\((?P<args>[^)]*)\))?"
    r"(?P<rest>.*)$",
    re.I | re.S,
)


def parse_create_table(sql_text):
    sql = strip_comments(sql_text)
    m = re.search(
        r'CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?["\[]?([A-Za-z0-9_.]+)["\]]?\s*\(',
        sql, re.I,
    )
    if not m:
        raise ValueError(
            "No se encontro 'CREATE TABLE <nombre> (' en el script. "
            "Verifica que sea un DDL de creacion de tabla valido."
        )
    table_name = m.group(1).split(".")[-1].upper()
    start = m.end() - 1
    depth, end = 0, None
    for i in range(start, len(sql)):
        if sql[i] == "(":
            depth += 1
        elif sql[i] == ")":
            depth -= 1
            if depth == 0:
                end = i
                break
    if end is None:
        raise ValueError("Parentesis no balanceados en el script SQL.")

    entries = split_top_level(sql[start + 1:end])
    columns = []
    pk_from_constraint = None
    unique_from_constraint = set()
    unparsed = []

    for entry in entries:
        e = entry.strip()
        upper = e.upper()
        if upper.startswith(("CONSTRAINT", "PRIMARY KEY", "FOREIGN KEY", "UNIQUE", "CHECK", "INDEX", "KEY ")):
            pk_match = re.search(r'PRIMARY\s+KEY\s*\(\s*["\[`]?([A-Za-z0-9_]+)', e, re.I)
            if pk_match:
                pk_from_constraint = pk_match.group(1).upper()
            uniq_match = re.search(r'UNIQUE\s*\(\s*["\[`]?([A-Za-z0-9_]+)', e, re.I)
            if uniq_match:
                unique_from_constraint.add(uniq_match.group(1).upper())
            continue

        cm = COLUMN_RE.match(e)
        if not cm:
            unparsed.append(e)
            continue

        name = cm.group("name").upper()
        sql_type = cm.group("type").upper()
        args = cm.group("args")
        rest_upper = (cm.group("rest") or "").upper()
        precision = scale = None
        if args:
            nums = [a.strip() for a in args.split(",")]
            if nums and nums[0].lstrip("-").isdigit():
                precision = int(nums[0])
            if len(nums) >= 2 and nums[1].lstrip("-").isdigit():
                scale = int(nums[1])

        columns.append({
            "name": name,
            "sql_type": sql_type,
            "precision": precision,
            "scale": scale,
            "is_pk": "PRIMARY KEY" in rest_upper,
            "is_unique": "UNIQUE" in rest_upper,
            "nullable": "NOT NULL" not in rest_upper,
        })

    pk_column = next((c["name"] for c in columns if c["is_pk"]), None) or pk_from_constraint
    for c in columns:
        if c["name"] in unique_from_constraint:
            c["is_unique"] = True

    return {
        "table_name": table_name,
        "columns": columns,
        "pk_column": pk_column,
        "unparsed": unparsed,
    }


def map_sql_type(col):
    t = col["sql_type"]
    precision, scale = col["precision"], col["scale"]
    if t in ("VARCHAR", "VARCHAR2", "NVARCHAR", "NVARCHAR2", "CHAR", "NCHAR", "CLOB", "NCLOB", "TEXT", "STRING"):
        return "String", None
    if t in ("NUMBER", "DECIMAL", "NUMERIC"):
        if scale and scale > 0:
            return "BigDecimal", "java.math.BigDecimal"
        if precision is not None and precision <= 9:
            return "Integer", None
        return "Long", None
    if t in ("INT", "INTEGER", "SMALLINT", "TINYINT", "INT2", "INT4", "SERIAL"):
        return "Integer", None
    if t in ("BIGINT", "INT8", "BIGSERIAL"):
        return "Long", None
    if t in ("FLOAT", "DOUBLE", "REAL", "FLOAT4", "FLOAT8"):
        return "Double", None
    if t == "DATE":
        return "LocalDate", "java.time.LocalDate"
    if t in ("TIMESTAMP", "DATETIME", "DATETIME2"):
        return "Instant", "java.time.Instant"
    if t in ("BOOLEAN", "BOOL", "BIT"):
        return "Boolean", None
    if t in ("BLOB", "RAW", "BYTEA", "VARBINARY", "BINARY"):
        return "byte[]", None
    return "String", "WARN"


# ---------------------------------------------------------------------------
# Render helpers (placeholders {{TOKEN}} via str.replace, sin llaves de f-string)
# ---------------------------------------------------------------------------

def render(template, mapping):
    out = template
    for k, v in mapping.items():
        out = out.replace("{{" + k + "}}", v)
    return out


def build_entity_fields(business_columns):
    lines, imports, warnings = [], set(), []
    for c in business_columns:
        java_type, imp = map_sql_type(c)
        if imp == "WARN":
            warnings.append(f"Tipo SQL '{c['sql_type']}' de {c['name']} no reconocido; se uso String por defecto.")
        elif imp:
            imports.add(imp)
        field = to_camel(c["name"])
        lines.append(f'  @Column(name = "{c["name"]}")')
        lines.append(f"  private {java_type} {field};")
        lines.append("")
    return "\n".join(lines).rstrip("\n"), imports, warnings


def build_vo_fields(business_columns):
    lines, imports = [], set()
    for c in business_columns:
        java_type, imp = map_sql_type(c)
        if imp and imp != "WARN":
            imports.add(imp)
        field = to_camel(c["name"])
        if not c["nullable"] and java_type == "String":
            imports.add("ec.com.kruger.validation.v3.javax.constraint.NotBlankConstraint")
            lines.append("  @NotBlankConstraint")
        if "EMAIL" in c["name"]:
            imports.add("jakarta.validation.constraints.Email")
            lines.append("  @Email")
        if java_type == "String" and c["precision"]:
            imports.add("jakarta.validation.constraints.Size")
            lines.append(f'  @Size(max = {c["precision"]}, message = "Limit {c["precision"]} characters")')
        lines.append(f"  private {java_type} {field};")
        lines.append("")
    return "\n".join(lines).rstrip("\n"), imports


def build_projection(var, fields):
    return (",\n            ").join(f"{var}Entity.{f}" for f in fields)


def fake_literal(java_type, field_name):
    """Expresion Java (con Faker) que produce un valor de prueba plausible para el tipo dado."""
    upper = field_name.upper()
    if java_type == "String":
        if "EMAIL" in upper:
            return "faker.internet().emailAddress()"
        return "faker.lorem().word()"
    if java_type == "Integer":
        return "faker.number().numberBetween(1, 1000)"
    if java_type == "Long":
        return "faker.number().randomNumber()"
    if java_type == "BigDecimal":
        return "java.math.BigDecimal.valueOf(faker.number().randomDouble(2, 1, 1000))"
    if java_type == "Double":
        return "faker.number().randomDouble(2, 1, 1000)"
    if java_type == "Instant":
        return "java.time.Instant.now()"
    if java_type == "LocalDate":
        return "java.time.LocalDate.now()"
    if java_type == "Boolean":
        return "Boolean.TRUE"
    return "null"


def build_fake_builder_chain(business_columns, indent):
    lines = []
    for c in business_columns:
        field = to_camel(c["name"])
        java_type, _ = map_sql_type(c)
        value = fake_literal(java_type, c["name"])
        lines.append(f"{indent}.{field}({value})")
    return "\n".join(lines)


def build_fake_setters(business_columns, var, indent):
    lines = []
    for c in business_columns:
        field = to_camel(c["name"])
        cap = capitalize_field(field)
        java_type, _ = map_sql_type(c)
        value = fake_literal(java_type, c["name"])
        lines.append(f"{indent}{var}.set{cap}({value});")
    return "\n".join(lines)


ENTITY_TMPL = """package {{BASE_PKG}}.{{package}}.entity;

import ec.com.kruger.spring.orm.v3.entity.AbstractBaseAuditableLockingIp;
import ec.com.smx.frameworkv2.security.view.v3.UserView;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.io.Serial;
{{EXTRA_IMPORTS}}import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.UuidGenerator.Style;

/**
 * {{Domain}} entity.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 * @version 1.0
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "{{TABLE_NAME}}")
public class {{Domain}}Entity extends AbstractBaseAuditableLockingIp<UserView, String> {

  @Serial
  private static final long serialVersionUID = 1L;

  @Id
  @UuidGenerator(style = Style.VERSION_7)
  @Column(name = "{{PK_COLUMN}}")
  private String {{pkField}};

{{ENTITY_FIELDS}}

  /**
   * Get entity id.
   */
  @Override
  public String getId() {
    return this.{{pkField}};
  }
}
"""

IREPOSITORY_TMPL = """package {{BASE_PKG}}.{{package}}.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import {{BASE_PKG}}.{{package}}.entity.{{Domain}}Entity;
import {{VO_BASE_PKG}}.common.FilterVo;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import org.springframework.data.domain.Page;

/**
 * {{Domain}} repository specification.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 * @version 1.0
 */
public interface I{{Domain}}Repository extends IQueryDslBaseRepository<{{Domain}}Entity> {

  /**
   * Get a list of {{domainPluralLower}} by filter and paginated.
   *
   * @param request   FilterVo
   * @param companyId company Id
   * @return Page {{Domain}}Vo
   */
  Page<{{Domain}}Vo> findByFilter(FilterVo request, Integer companyId);
{{EXIST_I_REPO}}
  /**
   * Update {{Domain}}.
   *
   * @param {{var}}Vo {{domainPluralLower}} Object
   * @return {{Domain}}Vo updated in DB
   */
  {{Domain}}Vo updateValues({{Domain}}Vo {{var}}Vo);

  /**
   * Update status {{var}}.
   *
   * @param {{pkField}} {{var}} Id
   * @param status new status value
   */
  void updateStatus(String {{pkField}}, Boolean status);

  /**
   * Find by id.
   *
   * @param {{pkField}} {{var}} Id
   * @return {{Domain}}Vo
   */
  {{Domain}}Vo findByCode(String {{pkField}});
}
"""

REPOSITORY_TMPL = """package {{BASE_PKG}}.{{package}}.repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.JPQLQuery;
import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import {{BASE_PKG}}.{{package}}.entity.{{Domain}}Entity;
import {{VO_BASE_PKG}}.common.FilterVo;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import ec.com.smx.frameworkv2.security.view.v3.QUserView;
import java.time.Instant;
{{STRINGUTILS_IMPORT}}import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import static com.querydsl.core.types.Projections.bean;
import static {{BASE_PKG}}.{{package}}.entity.Q{{Domain}}Entity.{{var}}Entity;

/**
 * {{Domain}} repository compiles with JPA and QUERYDSL.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 * @version 1.0
 */
@Lazy
@Repository
public class {{Domain}}Repository
    extends JPAQueryDslBaseRepository<{{Domain}}Entity>
    implements I{{Domain}}Repository {

  /**
   * Constructor.
   */
  public {{Domain}}Repository() {
    super({{Domain}}Entity.class);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Page<{{Domain}}Vo> findByFilter(FilterVo request, Integer companyId) {
    QUserView qUserViewCreated = new QUserView("qUserViewCreated");
    QUserView qUserViewUpdated = new QUserView("qUserViewUpdated");
    JPQLQuery<{{Domain}}Vo> query = from({{var}}Entity).select(
        bean({{Domain}}Vo.class,
            {{PROJECTION_FIELDS}},
            {{var}}Entity.createdDate, {{var}}Entity.status,
            qUserViewCreated.userName.as("createdUsername"),
            qUserViewUpdated.userName.as("modifiedUsername"))
    );
    query.innerJoin({{var}}Entity.createdBy, qUserViewCreated);
    query.leftJoin({{var}}Entity.lastModifiedBy, qUserViewUpdated);
    BooleanBuilder where = new BooleanBuilder();
    where.and({{var}}Entity.companyCode.eq(companyId));
    where.and({{var}}Entity.status.isTrue());
    query.where(where);
    Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
    return this.findPaged(query, pageable, request.getFilters());
  }
{{EXIST_REPO_IMPL}}
  /**
   * {@inheritDoc}
   */
  @Override
  public {{Domain}}Vo updateValues({{Domain}}Vo {{var}}Vo) {
    BooleanBuilder where = new BooleanBuilder();
    where.and({{var}}Entity.{{pkField}}.eq({{var}}Vo.get{{PkField}}()));
    where.and({{var}}Entity.companyCode.eq({{var}}Vo.getCompanyCode()));
    updateWithAuth({{var}}Entity)
        .where(where)
{{UPDATE_SET_FIELDS}}
        .execute();
    return {{var}}Vo;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void updateStatus(String {{pkField}}, Boolean status) {
    BooleanBuilder where = new BooleanBuilder();
    where.and({{var}}Entity.{{pkField}}.eq({{pkField}}));
    update({{var}}Entity)
        .where(where)
        .set({{var}}Entity.status, status)
        .set({{var}}Entity.lastModifiedDate, Instant.now())
        .execute();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public {{Domain}}Vo findByCode(String {{pkField}}) {
    JPQLQuery<{{Domain}}Vo> query = from({{var}}Entity)
        .select(bean({{Domain}}Vo.class, {{PROJECTION_FIELDS_FBC}}))
        .where({{var}}Entity.{{pkField}}.eq({{pkField}}));
    return query.fetchFirst();
  }
}
"""

ISERVICE_TMPL = """package {{BASE_PKG}}.{{package}}.service;

import ec.com.kruger.spring.service.v3.IBaseService;
import {{BASE_PKG}}.{{package}}.entity.{{Domain}}Entity;
import {{VO_BASE_PKG}}.common.FilterVo;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import org.springframework.data.domain.Page;

/**
 * {{Domain}} services specification.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 * @version 1.0
 */
public interface I{{Domain}}Service extends IBaseService<{{Domain}}Entity> {

  /**
   * Get a list of {{domainPluralLower}} by filter and paginated.
   *
   * @param request   FilterVo
   * @param companyId company Id
   * @return Page {{Domain}}Vo
   */
  Page<{{Domain}}Vo> findByFilter(FilterVo request, Integer companyId);

  /**
   * Find a {{var}} by id.
   *
   * @param id {{Domain}} id
   * @return {{Domain}}Vo {{var}}
   */
  {{Domain}}Vo findById(String id);

  /**
   * Save {{Domain}}.
   *
   * @param {{var}}Vo {{Domain}} Object
   */
  void save({{Domain}}Vo {{var}}Vo);

  /**
   * Update {{Domain}}.
   *
   * @param {{var}}Vo {{var}} Object
   * @return {{Domain}}Vo updated in DB
   */
  {{Domain}}Vo update({{Domain}}Vo {{var}}Vo);

  /**
   * Delete {{var}} by Id.
   *
   * @param {{pkField}} A {{var}} Id
   */
  void delete(String {{pkField}});
{{EXIST_I_SERVICE}}}
"""

SERVICE_TMPL = """package {{BASE_PKG}}.{{package}}.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import {{BASE_PKG}}.{{package}}.entity.{{Domain}}Entity;
import {{BASE_PKG}}.{{package}}.repository.I{{Domain}}Repository;
import {{BASE_PKG}}.util.ProjectUtil;
import {{VO_BASE_PKG}}.common.FilterVo;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * {{Domain}} service implementation.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 * @version 1.0
 */
@Lazy
@Service
public class {{Domain}}Service
    extends BaseService<{{Domain}}Entity, I{{Domain}}Repository>
    implements I{{Domain}}Service {

  /**
   * Constructor with dependencies.
   *
   * @param repository The repository to inject
   */
  public {{Domain}}Service(I{{Domain}}Repository repository) {
    super(repository);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @Transactional(readOnly = true)
  public Page<{{Domain}}Vo> findByFilter(FilterVo request, Integer companyId) {
    return this.repository.findByFilter(request, companyId);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @Transactional(readOnly = true)
  public {{Domain}}Vo findById(String id) {
    return this.repository.findByCode(id);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @Transactional
  public void save({{Domain}}Vo {{var}}Vo) {
    {{Domain}}Entity {{var}}Entity = ProjectUtil.convert({{var}}Vo, {{Domain}}Entity.class);
    this.repository.save({{var}}Entity);
    {{var}}Vo.set{{PkField}}({{var}}Entity.get{{PkField}}());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @Transactional
  public {{Domain}}Vo update({{Domain}}Vo {{var}}Vo) {
    return this.repository.updateValues({{var}}Vo);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @Transactional
  public void delete(String {{pkField}}) {
    this.repository.updateStatus({{pkField}}, Boolean.FALSE);
  }
{{EXIST_SERVICE_IMPL}}}
"""

VO_TMPL = """package {{VO_BASE_PKG}}.{{package}};

import {{VO_BASE_PKG}}.common.BaseAuditableVo;
{{VO_EXTRA_IMPORTS}}import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Class VO for {{var}} process.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 * @version 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class {{Domain}}Vo extends BaseAuditableVo {

  private String {{pkField}};

{{VO_FIELDS}}

  private String createdUsername;
  private String modifiedUsername;
}
"""

CONTROLLER_TMPL = """package {{CTRL_BASE_PKG}}.{{package}};

import ec.com.kruger.security.sso.spring.v3.util.KeycloakUserDTO;
import ec.com.kruger.security.sso.spring.v3.util.SecurityKeycloakUtil;
import ec.com.kruger.spring.vo.v3.common.BaseResponseVo;
import ec.com.kruger.spring.ws.v3.controller.BaseController;
import ec.com.kruger.validation.v3.javax.constraint.NotBlankConstraint;
import {{BASE_PKG}}.{{package}}.service.I{{Domain}}Service;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Class to controller {{var}} rest services.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 * @version 1.0
 */
@Validated
@RestController
@RequestMapping("/api/v1/{{PLURAL}}")
@Lazy
@Slf4j
@Tag(name = "{{Domain}}", description = "The {{DomainPlural}} API")
public class {{Domain}}Controller extends BaseController {

  @Lazy
  @Autowired
  private I{{Domain}}Service service;

  /**
   * Find a {{var}} by id.
   *
   * @param {{pkField}} {{Domain}} id
   * @return {{Domain}}Vo
   * @author {{AUTHOR}} on {{GEN_DATE}}.
   */
  @GetMapping(path = "/{{{pkField}}}")
  @Operation(summary = "Get {{Domain}} by id")
  public ResponseEntity<BaseResponseVo<{{Domain}}Vo>> getById(
      @PathVariable @NotBlankConstraint String {{pkField}}) {
    return ResponseEntity.ok(
        BaseResponseVo.<{{Domain}}Vo>builder().data(this.service.findById({{pkField}})).build());
  }

  /**
   * Save {{Domain}}.
   *
   * @param {{var}}Vo {{Domain}} Object
   * @return {{Domain}}Vo
   * @author {{AUTHOR}} on {{GEN_DATE}}.
   */
  @PostMapping(path = "")
  @Operation(summary = "Save {{Domain}}")
  public ResponseEntity<BaseResponseVo<Object>> save(@Valid @RequestBody {{Domain}}Vo {{var}}Vo) {
{{SAVE_BODY}}
  }

  /**
   * Update {{Domain}}.
   *
   * @param {{var}}Vo {{var}} Object
   * @return {{Domain}}Vo
   * @author {{AUTHOR}} on {{GEN_DATE}}.
   */
  @PostMapping(path = "/update")
  @Operation(summary = "Update {{Domain}}")
  public ResponseEntity<BaseResponseVo<{{Domain}}Vo>> update(@Valid @RequestBody {{Domain}}Vo {{var}}Vo) {
    KeycloakUserDTO userDTO = SecurityKeycloakUtil.getCurrentUserLogin();
    {{var}}Vo.setCompanyCode(userDTO.getCompanyID());
    return ResponseEntity.ok(
        BaseResponseVo.<{{Domain}}Vo>builder().data(this.service.update({{var}}Vo)).build());
  }

  /**
   * Delete {{Domain}}.
   *
   * @param {{pkField}} {{var}} id
   * @return BaseResponseVo
   * @author {{AUTHOR}} on {{GEN_DATE}}.
   */
  @PostMapping(path = "/delete/{{{pkField}}}")
  @Operation(summary = "Delete {{Domain}}")
  public ResponseEntity<BaseResponseVo<Object>> delete(
      @PathVariable @NotBlankConstraint String {{pkField}}) {
    this.service.delete({{pkField}});
    return ResponseEntity.ok(BaseResponseVo.builder().build());
  }
}
"""

CONTROLLER_V2_TMPL = """package {{CTRL_BASE_PKG}}.{{package}}.v2;

import ec.com.kruger.security.sso.spring.v3.util.KeycloakUserDTO;
import ec.com.kruger.security.sso.spring.v3.util.SecurityKeycloakUtil;
import ec.com.kruger.spring.vo.v3.common.BaseResponseVo;
import ec.com.kruger.spring.ws.v3.controller.BaseController;
import {{BASE_PKG}}.{{package}}.service.I{{Domain}}Service;
import {{VO_BASE_PKG}}.common.FilterVo;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class to controller {{var}} rest services.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v2/{{PLURAL}}")
@Lazy
@Slf4j
@Tag(name = "{{Domain}}", description = "The {{DomainPlural}} API v2")
public class {{Domain}}ControllerV2 extends BaseController {

  @Lazy
  @Autowired
  private I{{Domain}}Service service;

  /**
   * Get a list of {{domainPluralLower}} by filter and paginated.
   *
   * @param request FilterVo
   * @return BaseResponseVo
   * @author {{AUTHOR}} on {{GEN_DATE}}.
   */
  @PostMapping(path = "")
  @Operation(summary = "Get list of {{domainPluralLower}} by filter and paginated")
  public ResponseEntity<BaseResponseVo<Page<{{Domain}}Vo>>> findByFilter(
      @RequestBody FilterVo request) {
    KeycloakUserDTO userDTO = SecurityKeycloakUtil.getCurrentUserLogin();
    return ResponseEntity.ok(
        BaseResponseVo.<Page<{{Domain}}Vo>>builder()
            .data(this.service.findByFilter(request, userDTO.getCompanyID())).build());
  }
}
"""


ENTITY_TEST_TMPL = """package {{BASE_PKG}}.{{package}}.entity;

import net.datafaker.Faker;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {{Domain}} entity test.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 */
class {{Domain}}EntityTest {

  private final Faker faker = new Faker();

  /**
   * Test.
   */
  @Test
  void testGetId() {
    {{Domain}}Entity {{var}}Entity = {{Domain}}Entity.builder()
{{ENTITY_TEST_FIELDS}}
        .build();
    Assertions.assertEquals({{var}}Entity.get{{PkField}}(), {{var}}Entity.getId());
  }
}
"""

REPOSITORY_TEST_TMPL = """package {{BASE_PKG}}.{{package}}.repository;

import {{BASE_PKG}}.{{package}}.entity.{{Domain}}Entity;
import {{VO_BASE_PKG}}.common.FilterVo;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import ec.com.smx.frameworkv2.security.view.v3.UserView;
import java.time.Instant;
import net.datafaker.Faker;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * {{Domain}} repository test.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
class {{Domain}}RepositoryTest {

  private final Faker faker = new Faker();
  {{Domain}}Entity {{var}}Entity1;
  {{Domain}}Vo {{var}} = new {{Domain}}Vo();

  @Autowired
  private TestEntityManager entityManager;

  @Autowired
  private I{{Domain}}Repository repository;

  /**
   * Setup test data.
   */
  @BeforeEach
  void setup() {
    UserView user = new UserView();
    user.setUserId("FRM0");
    user.setUserName("TestUser");
    user.setUserCompleteName("Test User Complete");
    user.setUserStatus("ACTIVE");
    user.setUserEmail("testuser@example.com");
    user.setUserPasswordEncrypted("encryptedpassword");
    user.setUserPasswordCaducityDate(Instant.now());
    user.setUserRawPassword("rawpassword");
    entityManager.persist(user);

    {{var}}Entity1 = entityManager.persist(
        {{Domain}}Entity.builder()
{{REPO_TEST_ENTITY_FIELDS_12}}
            .build()
    );
    entityManager.persist(
        {{Domain}}Entity.builder()
{{REPO_TEST_ENTITY_FIELDS_12}}
            .build()
    );
    entityManager.persist(
        {{Domain}}Entity.builder()
{{REPO_TEST_ENTITY_FIELDS_12}}
            .build()
    );
  }

  /**
   * Test.
   */
  @Test
  void testFindFilter() throws Exception {
    FilterVo filter = FilterVo.builder()
        .filters(java.util.Collections.emptyList())
        .page(1)
        .size(2)
        .build();
    Page<{{Domain}}Vo> {{var}}Entities = repository.findByFilter(filter, 1);
    Assertions.assertEquals(2, {{var}}Entities.getSize());
  }
{{REPO_TEST_EXIST}}
  /**
   * Test.
   */
  @Test
  void testFind{{Domain}}ById() {
    {{Domain}}Entity {{var}}Entity = repository.findById({{var}}Entity1.getId());
    Assertions.assertEquals({{var}}Entity1.get{{PkField}}(), {{var}}Entity.getId());
  }

  /**
   * Test.
   */
  @Test
  void testSave{{Domain}}() {
    {{Domain}}Entity {{var}}Entity2 = {{Domain}}Entity.builder()
{{REPO_TEST_ENTITY_FIELDS_8}}
        .build();
    repository.save({{var}}Entity2);
    {{Domain}}Entity {{var}}Entity = repository.findById({{var}}Entity2.getId());
    Assertions.assertEquals({{var}}Entity2.getId(), {{var}}Entity.getId());
  }

  /**
   * Test.
   */
  @Test
  void testUpdate{{Domain}}() {
{{REPO_TEST_UPDATE_ENTITY}}  }

  /**
   * Test.
   */
  @Test
  void testUpdateValues() {
{{REPO_TEST_UPDATE_VALUES}}
    repository.updateValues({{var}});
    Assertions.assertNotNull({{var}});
  }

  /**
   * Test.
   */
  @Test
  void testUpdateStatus() {
    repository.updateStatus({{var}}Entity1.getId(), Boolean.FALSE);
    Assertions.assertNotNull({{var}}Entity1);
  }
}
"""

SERVICE_TEST_TMPL = """package {{BASE_PKG}}.{{package}}.service;

import {{BASE_PKG}}.{{package}}.repository.I{{Domain}}Repository;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import net.datafaker.Faker;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {{Domain}} service test.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 */
@ExtendWith(MockitoExtension.class)
class {{Domain}}ServiceTest {

  private final Faker faker = new Faker();

  @InjectMocks
  private {{Domain}}Service service;

  @Mock
  private I{{Domain}}Repository repository;

  /**
   * Test.
   */
  @Test
  void testFindById() {
    {{Domain}}Vo {{var}}Vo = {{Domain}}Vo.builder()
{{SERVICE_TEST_VO_FIELDS}}
        .build();
    when(this.repository.findByCode(any(String.class))).thenReturn({{var}}Vo);
    {{Domain}}Vo result = this.service.findById("id");
    Assertions.assertEquals({{var}}Vo, result);
  }

  /**
   * Test.
   */
  @Test
  void testSave() {
    {{Domain}}Vo {{var}}Vo = {{Domain}}Vo.builder()
{{SERVICE_TEST_VO_FIELDS}}
        .build();
    this.service.save({{var}}Vo);
    Assertions.assertNotNull({{var}}Vo);
  }

  /**
   * Test.
   */
  @Test
  void testUpdate() {
    {{Domain}}Vo {{var}}Vo = {{Domain}}Vo.builder()
        .{{pkField}}("id")
{{SERVICE_TEST_VO_FIELDS}}
        .build();
    when(this.repository.updateValues({{var}}Vo)).thenReturn({{var}}Vo);
    {{Domain}}Vo result = this.service.update({{var}}Vo);
    Assertions.assertEquals({{var}}Vo, result);
  }

  /**
   * Test.
   */
  @Test
  void testDelete() {
    this.service.delete("id");
    verify(repository, times(1)).updateStatus("id", Boolean.FALSE);
  }
{{SERVICE_TEST_EXIST}}}
"""

CONTROLLER_TEST_TMPL = """package {{CTRL_BASE_PKG}}.{{package}};

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ec.com.kruger.spring.ws.v3.controller.test.MockMvcControllerBaseTest;
import {{BASE_PKG}}.{{package}}.service.I{{Domain}}Service;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import java.io.Serial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {{Domain}} controller test.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 */
@ExtendWith({MockitoExtension.class})
class {{Domain}}ControllerTest extends MockMvcControllerBaseTest {

  private static final String UNSUPPORTED_OPERATION = "Unsupported operation";
  private final Faker faker = new Faker();

  @InjectMocks
  private {{Domain}}Controller controller;

  @Mock
  private I{{Domain}}Service service;

  /**
   * Setup.
   *
   * @param provider RestDocs provider
   */
  @BeforeEach
  void setup(RestDocumentationContextProvider provider) throws Exception {
    super.setUpBase(controller, provider);
    objectMapper.registerModule(new JavaTimeModule());
  }

  /**
   * Test.
   */
  @Test
  void testFindById() throws Exception {
    {{Domain}}Vo {{var}}Vo = {{Domain}}Vo.builder()
{{CTRL_TEST_VO_FIELDS}}
        .build();
    when(this.service.findById(any(String.class))).thenReturn({{var}}Vo);

    mockMvc
        .perform(
            get("{{CONTEXT_PATH}}/api/v1/{{PLURAL}}/id")
                .contextPath("{{CONTEXT_PATH}}")
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andDo(MockMvcResultHandlers.print());
    verify(service, times(1)).findById("id");
  }

  /**
   * Test.
   */
  @Test
  void testSave() throws Exception {
    {{Domain}}Vo {{var}}Vo = {{Domain}}Vo.builder()
{{CTRL_TEST_VO_FIELDS}}
        .build();
{{CTRL_TEST_SAVE_MOCK}}
    mockMvc
        .perform(
            post("{{CONTEXT_PATH}}/api/v1/{{PLURAL}}")
                .contextPath("{{CONTEXT_PATH}}")
                .content(objectMapper.writeValueAsString({{var}}Vo))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andDo(MockMvcResultHandlers.print());
    verify(service, times(1)).save(any({{Domain}}Vo.class));
  }

  /**
   * Test.
   */
  @Test
  void testUpdate() throws Exception {
    loginKeyCloak();
    {{Domain}}Vo {{var}}Vo = {{Domain}}Vo.builder()
        .{{pkField}}("id")
{{CTRL_TEST_VO_FIELDS}}
        .build();
    when(this.service.update(any({{Domain}}Vo.class))).thenReturn({{var}}Vo);

    mockMvc
        .perform(
            post("{{CONTEXT_PATH}}/api/v1/{{PLURAL}}/update")
                .contextPath("{{CONTEXT_PATH}}")
                .content(objectMapper.writeValueAsString({{var}}Vo))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andDo(MockMvcResultHandlers.print());
    ArgumentCaptor<{{Domain}}Vo> {{var}}Captor = ArgumentCaptor.forClass({{Domain}}Vo.class);
    verify(service, times(1)).update({{var}}Captor.capture());
  }

  /**
   * Test.
   */
  @Test
  void testDelete() throws Exception {
    mockMvc
        .perform(
            post("{{CONTEXT_PATH}}/api/v1/{{PLURAL}}/delete/id")
                .contextPath("{{CONTEXT_PATH}}")
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andDo(MockMvcResultHandlers.print());
    verify(service, times(1)).delete("id");
  }

  /**
   * Simulate a Keycloak login for the security context.
   */
  public void loginKeyCloak() {
    final String KEY = "service-account-";
    Authentication auth = new Authentication() {
      @Serial
      private static final long serialVersionUID = 1L;

      @Override
      public String getName() {
        return KEY.concat("FRM0").concat(KEY).concat("0919546150");
      }

      @Override
      public boolean isAuthenticated() {
        return true;
      }

      @Override
      public void setAuthenticated(boolean isAuthenticated)
          throws IllegalArgumentException {
        throw new UnsupportedOperationException(UNSUPPORTED_OPERATION);
      }

      @Override
      public Object getPrincipal() {
        return null;
      }

      @Override
      public Object getDetails() {
        return null;
      }

      @Override
      public Object getCredentials() {
        return null;
      }

      @Override
      public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ADMIN"));
        return authorities;
      }
    };
    SecurityContextHolder.getContext().setAuthentication(auth);
  }
}
"""

CONTROLLER_V2_TEST_TMPL = """package {{CTRL_BASE_PKG}}.{{package}}.v2;

import ec.com.kruger.spring.ws.v3.controller.test.MockMvcControllerBaseTest;
import {{BASE_PKG}}.{{package}}.service.I{{Domain}}Service;
import {{VO_BASE_PKG}}.common.FilterVo;
import {{VO_BASE_PKG}}.{{package}}.{{Domain}}Vo;
import java.io.Serial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {{Domain}} controller v2 test.
 *
 * @author {{AUTHOR}} on {{GEN_DATE}}.
 */
@ExtendWith({MockitoExtension.class})
class {{Domain}}ControllerV2Test extends MockMvcControllerBaseTest {

  @InjectMocks
  private {{Domain}}ControllerV2 controller;

  @Mock
  private I{{Domain}}Service service;

  /**
   * Setup.
   *
   * @param provider RestDocs provider
   */
  @BeforeEach
  void setup(RestDocumentationContextProvider provider) throws Exception {
    loginKeyCloak();
    super.setUpBase(controller, provider);
  }

  /**
   * Test.
   */
  @Test
  void testFindByFilter() throws Exception {
    FilterVo filter = FilterVo.builder().filters(null).page(1).size(2).build();

    Pageable pageable = PageRequest.of(0, 2);
    Page<{{Domain}}Vo> response = Page.empty(pageable);
    when(this.service.findByFilter(filter, 1)).thenReturn(response);
    mockMvc
        .perform(
            post("{{CONTEXT_PATH}}/api/v2/{{PLURAL}}")
                .contextPath("{{CONTEXT_PATH}}")
                .content(objectMapper.writeValueAsString(filter))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andDo(MockMvcResultHandlers.print());
    verify(service, times(1)).findByFilter(filter, 1);
  }

  /**
   * Simulate a Keycloak login for the security context.
   */
  public void loginKeyCloak() {
    final String KEY = "service-account-";
    Authentication auth = new Authentication() {
      @Serial
      private static final long serialVersionUID = 1L;

      @Override
      public String getName() {
        return KEY.concat("FRM0").concat(KEY).concat("0919546150");
      }

      @Override
      public boolean isAuthenticated() {
        return true;
      }

      @Override
      public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
        // no-op: not needed for this test context
      }

      @Override
      public Object getPrincipal() {
        return null;
      }

      @Override
      public Object getDetails() {
        return null;
      }

      @Override
      public Object getCredentials() {
        return null;
      }

      @Override
      public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ADMIN"));
        return authorities;
      }
    };
    SecurityContextHolder.getContext().setAuthentication(auth);
  }
}
"""


def build_context(pkgs, package, domain, var, plural, table_name, pk_column, pk_field,
                   author, gen_date, context_path):
    return {
        "BASE_PKG": pkgs["base_package"],
        "VO_BASE_PKG": pkgs["vo_base_package"],
        "CTRL_BASE_PKG": pkgs["controller_base_package"],
        "package": package,
        "Domain": domain,
        "var": var,
        "PLURAL": plural,
        "DomainPlural": capitalize_field(plural),
        "domainPluralLower": plural,
        "TABLE_NAME": table_name,
        "PK_COLUMN": pk_column,
        "pkField": pk_field,
        "PkField": capitalize_field(pk_field),
        "AUTHOR": author,
        "GEN_DATE": gen_date,
        "CONTEXT_PATH": context_path,
    }


def generate_files(pkgs, domain_raw, sql_text, author, gen_date, context_path, plural_override=None):
    package, domain, var = normalize_domain(domain_raw)
    parsed = parse_create_table(sql_text)
    table_name = parsed["table_name"]
    pk_column = parsed["pk_column"]
    warnings = list(f"Linea no reconocida en el SQL (se omitio): {u}" for u in parsed["unparsed"])

    if not pk_column:
        raise ValueError(
            "No se detecto una PRIMARY KEY en el script SQL. Agrega 'PRIMARY KEY (COLUMNA)' "
            "o marca la columna con 'PRIMARY KEY' inline y vuelve a intentar."
        )

    all_columns = parsed["columns"]
    pk_col_def = next((c for c in all_columns if c["name"] == pk_column), None)
    if pk_col_def and pk_col_def["sql_type"] not in (
        "VARCHAR", "VARCHAR2", "NVARCHAR", "NVARCHAR2", "CHAR", "NCHAR",
    ):
        warnings.append(
            f"La PK '{pk_column}' es de tipo SQL '{pk_col_def['sql_type']}', pero el framework "
            "(AbstractBaseAuditableLockingIp) usa PK String con UUID v7. Se genero como String; "
            "ajusta el script SQL o el mapeo si necesitas otro tipo."
        )

    business_columns = [c for c in all_columns if c["name"] != pk_column and c["name"] not in AUDIT_COLUMNS]
    audit_found = [c["name"] for c in all_columns if c["name"] in AUDIT_COLUMNS]

    unique_col = next((c for c in business_columns if c["is_unique"]), None)
    pk_field = var + "Id"
    plural = plural_override or pluralize(var)

    ctx = build_context(
        pkgs, package, domain, var, plural, table_name, pk_column, pk_field,
        author, gen_date, context_path,
    )

    entity_fields, entity_imports, type_warnings = build_entity_fields(business_columns)
    warnings.extend(type_warnings)
    vo_fields, vo_imports = build_vo_fields(business_columns)

    business_field_names = [to_camel(c["name"]) for c in business_columns]
    update_fields = [c for c in business_columns if not c["is_unique"]]

    # --- ENTITY ---
    extra_imports_block = "".join(f"import {imp};\n" for imp in sorted(entity_imports))
    entity_src = render(ENTITY_TMPL, {
        **ctx,
        "EXTRA_IMPORTS": extra_imports_block,
        "ENTITY_FIELDS": entity_fields,
    })

    # --- EXIST (opcional, solo si hay columna UNIQUE) ---
    if unique_col:
        unique_field = to_camel(unique_col["name"])
        exist_i_repo = (
            "\n  /**\n"
            f"   * Verify existing {var} by {unique_field}.\n"
            "   *\n"
            f"   * @param {unique_field} {unique_field}\n"
            "   * @return Boolean\n"
            "   */\n"
            f"  boolean exist(String {unique_field});\n"
        )
        exist_repo_impl = (
            "\n  /**\n"
            "   * {@inheritDoc}\n"
            "   */\n"
            "  @Override\n"
            "  public boolean exist(String " + unique_field + ") {\n"
            f"    JPQLQuery<String> query = from({var}Entity).select({var}Entity.{pk_field});\n"
            "    BooleanBuilder where = new BooleanBuilder();\n"
            f"    where.and({var}Entity.{unique_field}.eq({unique_field}));\n"
            f"    where.and({var}Entity.status.isTrue());\n"
            "    query.where(where);\n"
            "    String response = query.fetchFirst();\n"
            "    return StringUtils.isNotBlank(response);\n"
            "  }\n"
        )
        exist_i_service = (
            "\n  /**\n"
            f"   * Verify existing {var} by {unique_field}.\n"
            "   *\n"
            f"   * @param {unique_field} {unique_field}\n"
            "   * @return Boolean\n"
            "   */\n"
            f"  boolean exist(String {unique_field});\n"
        )
        exist_service_impl = (
            "\n  /**\n"
            "   * {@inheritDoc}\n"
            "   */\n"
            "  @Override\n"
            "  @Transactional(readOnly = true)\n"
            f"  public boolean exist(String {unique_field}) {{\n"
            f"    return this.repository.exist({unique_field});\n"
            "  }\n"
        )
        save_body = (
            f"    if (this.service.exist({var}Vo.get{capitalize_field(unique_field)}())) {{\n"
            "      return ResponseEntity.ok().body(BaseResponseVo.builder().code(1).build());\n"
            "    }\n"
            f"    this.service.save({var}Vo);\n"
            f"    return ResponseEntity.ok(BaseResponseVo.builder().data({var}Vo).build());"
        )
        stringutils_import = "import org.apache.commons.lang3.StringUtils;\n"
    else:
        exist_i_repo = ""
        exist_repo_impl = ""
        exist_i_service = ""
        exist_service_impl = ""
        save_body = (
            f"    this.service.save({var}Vo);\n"
            f"    return ResponseEntity.ok(BaseResponseVo.builder().data({var}Vo).build());"
        )
        stringutils_import = ""

    # --- IREPOSITORY / REPOSITORY ---
    irepository_src = render(IREPOSITORY_TMPL, {**ctx, "EXIST_I_REPO": exist_i_repo})

    projection_fields = build_projection(var, [pk_field] + business_field_names)
    update_set_lines = "\n".join(
        f"        .set({var}Entity.{to_camel(c['name'])}, {var}Vo.get{capitalize_field(to_camel(c['name']))}())"
        for c in update_fields
    ) or "        // sin campos adicionales que actualizar"
    repository_src = render(REPOSITORY_TMPL, {
        **ctx,
        "STRINGUTILS_IMPORT": stringutils_import,
        "PROJECTION_FIELDS": projection_fields,
        "PROJECTION_FIELDS_FBC": projection_fields,
        "EXIST_REPO_IMPL": exist_repo_impl,
        "UPDATE_SET_FIELDS": update_set_lines,
    })

    # --- ISERVICE / SERVICE ---
    iservice_src = render(ISERVICE_TMPL, {**ctx, "EXIST_I_SERVICE": exist_i_service})
    service_src = render(SERVICE_TMPL, {**ctx, "EXIST_SERVICE_IMPL": exist_service_impl})

    # --- VO ---
    vo_extra_imports_block = "".join(f"import {imp};\n" for imp in sorted(vo_imports))
    vo_src = render(VO_TMPL, {**ctx, "VO_EXTRA_IMPORTS": vo_extra_imports_block, "VO_FIELDS": vo_fields})

    # --- CONTROLLER / CONTROLLER V2 ---
    controller_src = render(CONTROLLER_TMPL, {**ctx, "SAVE_BODY": save_body})
    controller_v2_src = render(CONTROLLER_V2_TMPL, ctx)

    # --- TESTS (siempre se generan, tomando como referencia los tests de person) ---
    pk_field_cap = capitalize_field(pk_field)

    entity_test_fields = build_fake_builder_chain(business_columns, "        ")
    repo_test_entity_fields_12 = build_fake_builder_chain(business_columns, "            ")
    repo_test_entity_fields_8 = build_fake_builder_chain(business_columns, "        ")
    service_test_vo_fields = build_fake_builder_chain(business_columns, "        ")
    ctrl_test_vo_fields = build_fake_builder_chain(business_columns, "        ")

    if unique_col:
        unique_field = to_camel(unique_col["name"])
        unique_field_cap = capitalize_field(unique_field)
        repo_test_exist = (
            "\n  /**\n"
            "   * Test.\n"
            "   */\n"
            "  @Test\n"
            "  void testExist() {\n"
            f"    Boolean test = repository.exist({var}Entity1.get{unique_field_cap}());\n"
            "    Assertions.assertEquals(Boolean.TRUE, test);\n"
            "  }\n"
        )
        service_test_exist = (
            "\n  /**\n"
            "   * Test.\n"
            "   */\n"
            "  @Test\n"
            "  void testExist() {\n"
            "    when(this.repository.exist(any(String.class))).thenReturn(true);\n"
            "    boolean result = this.service.exist(\"value\");\n"
            "    Assertions.assertTrue(result);\n"
            "  }\n"
        )
        ctrl_test_save_mock = (
            f"    when(this.service.exist({var}Vo.get{unique_field_cap}())).thenReturn(false);\n"
        )
    else:
        repo_test_exist = ""
        service_test_exist = ""
        ctrl_test_save_mock = ""

    first_string_col = next((c for c in business_columns if map_sql_type(c)[0] == "String"), None)
    if first_string_col:
        fsc_cap = capitalize_field(to_camel(first_string_col["name"]))
        repo_test_update_entity = (
            f"    {var}Entity1.set{fsc_cap}(\"UPDATED_VALUE\");\n"
            f"    repository.update({var}Entity1);\n"
            f"    {domain}Entity {var}Entity = repository.findById({var}Entity1.getId());\n"
            f"    Assertions.assertEquals(\"UPDATED_VALUE\", {var}Entity.get{fsc_cap}());\n"
        )
    else:
        repo_test_update_entity = (
            f"    repository.update({var}Entity1);\n"
            f"    {domain}Entity {var}Entity = repository.findById({var}Entity1.getId());\n"
            f"    Assertions.assertEquals({var}Entity1.getId(), {var}Entity.getId());\n"
        )

    repo_test_update_values = (
        build_fake_setters(business_columns, var, "    ")
        + ("\n" if business_columns else "")
        + f"    {var}.set{pk_field_cap}({var}Entity1.get{pk_field_cap}());\n"
        f"    {var}.setCompanyCode(1);\n"
        f"    {var}.setLastModifiedByUser(\"FRM0\");\n"
        f"    {var}.setStatus(true);"
    )

    entity_test_src = render(ENTITY_TEST_TMPL, {**ctx, "ENTITY_TEST_FIELDS": entity_test_fields})
    repository_test_src = render(REPOSITORY_TEST_TMPL, {
        **ctx,
        "REPO_TEST_ENTITY_FIELDS_12": repo_test_entity_fields_12,
        "REPO_TEST_ENTITY_FIELDS_8": repo_test_entity_fields_8,
        "REPO_TEST_EXIST": repo_test_exist,
        "REPO_TEST_UPDATE_ENTITY": repo_test_update_entity,
        "REPO_TEST_UPDATE_VALUES": repo_test_update_values,
    })
    service_test_src = render(SERVICE_TEST_TMPL, {
        **ctx,
        "SERVICE_TEST_VO_FIELDS": service_test_vo_fields,
        "SERVICE_TEST_EXIST": service_test_exist,
    })
    controller_test_src = render(CONTROLLER_TEST_TMPL, {
        **ctx,
        "CTRL_TEST_VO_FIELDS": ctrl_test_vo_fields,
        "CTRL_TEST_SAVE_MOCK": ctrl_test_save_mock,
    })
    controller_v2_test_src = render(CONTROLLER_V2_TEST_TMPL, ctx)

    base_path = pkgs["base_package"].replace(".", "/")
    vo_path = pkgs["vo_base_package"].replace(".", "/")
    ctrl_path = pkgs["controller_base_package"].replace(".", "/")

    files = {
        f"fwk-base-client/src/main/java/{base_path}/{package}/entity/{domain}Entity.java": entity_src,
        f"fwk-base-client/src/main/java/{base_path}/{package}/repository/I{domain}Repository.java": irepository_src,
        f"fwk-base-client/src/main/java/{base_path}/{package}/service/I{domain}Service.java": iservice_src,
        f"fwk-base-core/src/main/java/{base_path}/{package}/repository/{domain}Repository.java": repository_src,
        f"fwk-base-core/src/main/java/{base_path}/{package}/service/{domain}Service.java": service_src,
        f"fwk-base-vo/src/main/java/{vo_path}/{package}/{domain}Vo.java": vo_src,
        f"fwk-base-services/src/main/java/{ctrl_path}/{package}/{domain}Controller.java": controller_src,
        f"fwk-base-services/src/main/java/{ctrl_path}/{package}/v2/{domain}ControllerV2.java": controller_v2_src,
        f"fwk-base-client/src/test/java/{base_path}/{package}/entity/{domain}EntityTest.java": entity_test_src,
        f"fwk-base-core/src/test/java/{base_path}/{package}/repository/{domain}RepositoryTest.java": repository_test_src,
        f"fwk-base-core/src/test/java/{base_path}/{package}/service/{domain}ServiceTest.java": service_test_src,
        f"fwk-base-services/src/test/java/{ctrl_path}/{package}/{domain}ControllerTest.java": controller_test_src,
        f"fwk-base-services/src/test/java/{ctrl_path}/{package}/v2/{domain}ControllerV2Test.java": controller_v2_test_src,
    }

    report = {
        "package": package,
        "domain": domain,
        "var": var,
        "table_name": table_name,
        "pk_column": pk_column,
        "pk_field": pk_field,
        "unique_field": to_camel(unique_col["name"]) if unique_col else None,
        "business_fields": [(c["name"], to_camel(c["name"]), map_sql_type(c)[0]) for c in business_columns],
        "audit_excluded": audit_found,
        "warnings": warnings,
    }
    return files, report


def patch_base_configuration(repo_root: Path, base_package: str, package: str):
    cfg_path = find_base_configuration(repo_root)
    if not cfg_path:
        return None, (
            "No se encontro BaseConfiguration.java (una clase con @EntityScan + @EnableJpaRepositories) "
            "bajo fwk-base-core; registra el nuevo paquete manualmente."
        )

    text = cfg_path.read_text(encoding="utf-8")
    entity_pkg = f"{base_package}.{package}.entity"
    repo_pkg = f"{base_package}.{package}.repository"
    changed = False

    if entity_pkg not in text:
        m = re.search(r'(@EntityScan\([^)]*basePackages\s*=\s*\{)([^}]*)(\})', text, re.S)
        if m:
            text = text[:m.start(2)] + m.group(2).rstrip() + f', "{entity_pkg}"' + text[m.end(2):]
            changed = True

    if repo_pkg not in text:
        m = re.search(r'(@EnableJpaRepositories\([^)]*basePackages\s*=\s*\{)([^}]*)(\})', text, re.S)
        if m:
            text = text[:m.start(2)] + m.group(2).rstrip() + f', "{repo_pkg}"' + text[m.end(2):]
            changed = True

    if changed:
        cfg_path.write_text(text, encoding="utf-8")
        return str(cfg_path), None
    return None, "El paquete ya estaba registrado en BaseConfiguration (o no se pudo localizar el arreglo basePackages; revisa manualmente)."


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--domain", required=True, help="Nombre de dominio, ej. 'vehicle' o 'purchaseOrder'")
    ap.add_argument("--sql", help="Script CREATE TABLE como texto")
    ap.add_argument("--sql-file", help="Ruta a un archivo con el script CREATE TABLE")
    ap.add_argument("--repo-root", default=".", help="Raiz del repo fwk-base-root (default: directorio actual)")
    ap.add_argument("--plural", help="Forma plural para la ruta REST (default: heuristica automatica)")
    ap.add_argument("--base-package", help="Paquete raiz del proyecto (default: detectado de una *Entity.java existente)")
    ap.add_argument("--vo-package", help="Paquete raiz de los Vo (default: detectado de un *Vo.java existente)")
    ap.add_argument("--controller-package", help="Paquete raiz de los Controllers (default: detectado de un *Controller.java existente)")
    ap.add_argument("--force", action="store_true", help="Sobrescribir archivos existentes")
    ap.add_argument("--dry-run", action="store_true", help="Solo mostrar que se generaria, sin escribir")
    args = ap.parse_args()

    if not args.sql and not args.sql_file:
        ap.error("Debes indicar --sql o --sql-file con el script CREATE TABLE.")

    sql_text = args.sql
    if args.sql_file:
        sql_text = Path(args.sql_file).read_text(encoding="utf-8")

    repo_root = Path(args.repo_root).resolve()
    missing = [m for m in MODULES if not (repo_root / m).is_dir()]
    if missing:
        print(f"ERROR: no se encontraron los modulos {missing} bajo {repo_root}.", file=sys.stderr)
        print("Pasa --repo-root apuntando a la raiz de fwk-base-root.", file=sys.stderr)
        sys.exit(1)

    try:
        pkgs = detect_project_packages(repo_root, overrides={
            "base_package": args.base_package,
            "vo_package": args.vo_package,
            "controller_package": args.controller_package,
        })
    except ValueError as e:
        print(f"ERROR: {e}", file=sys.stderr)
        sys.exit(1)

    author = detect_author(repo_root)
    gen_date = datetime.date.today().strftime("%d/%m/%Y")
    context_path = detect_context_path(repo_root)

    try:
        files, report = generate_files(
            pkgs, args.domain, sql_text, author, gen_date, context_path, args.plural,
        )
    except ValueError as e:
        print(f"ERROR: {e}", file=sys.stderr)
        sys.exit(1)

    print("=" * 70)
    print(f"Paquete raiz      : {pkgs['base_package']}  (vo: {pkgs['vo_base_package']}, controller: {pkgs['controller_base_package']})")
    print(f"Autor (javadoc)   : {author} on {gen_date}")
    print(f"Dominio           : {report['domain']}  (paquete: {report['package']}, var: {report['var']})")
    print(f"Tabla SQL         : {report['table_name']}")
    print(f"PK                : {report['pk_column']}  ->  {report['pk_field']} (String, UUID v7)")
    print(f"Campo unico       : {report['unique_field'] or '(ninguno detectado; sin chequeo de duplicados)'}")
    print("Campos de negocio mapeados:")
    for sql_name, field, jtype in report["business_fields"]:
        print(f"  - {sql_name:30s} -> {field:25s} : {jtype}")
    if report["audit_excluded"]:
        print(f"Columnas de auditoria excluidas (ya provistas por AbstractBaseAuditableLockingIp): {report['audit_excluded']}")
    if report["warnings"]:
        print("Advertencias:")
        for w in report["warnings"]:
            print(f"  ! {w}")
    print("=" * 70)

    written = []
    for rel_path, content in files.items():
        full_path = repo_root / rel_path
        if full_path.exists() and not args.force:
            print(f"SKIP (ya existe, usa --force para sobrescribir): {rel_path}")
            continue
        if args.dry_run:
            print(f"[dry-run] se escribiria: {rel_path}")
            continue
        full_path.parent.mkdir(parents=True, exist_ok=True)
        full_path.write_text(content, encoding="utf-8")
        written.append(rel_path)
        print(f"OK   {rel_path}")

    if not args.dry_run:
        cfg_written, cfg_msg = patch_base_configuration(repo_root, pkgs["base_package"], report["package"])
        if cfg_written:
            print(f"OK   BaseConfiguration.java actualizado (EntityScan/EnableJpaRepositories) -> {cfg_written}")
        elif cfg_msg:
            print(f"NOTA: {cfg_msg}")

    print("=" * 70)
    print(f"Listo. Archivos generados: {len(written)}")
    print("Siguiente paso sugerido: compilar el proyecto y revisar validaciones en el Vo generado.")


if __name__ == "__main__":
    main()
