package ec.com.smx.bkp.config;

import java.util.Locale;
import java.util.Set;
import org.hibernate.boot.model.relational.Namespace;
import org.hibernate.boot.model.relational.Sequence;
import org.hibernate.mapping.Table;
import org.hibernate.tool.schema.spi.SchemaFilter;
import org.hibernate.tool.schema.spi.SchemaFilterProvider;

/** Limits Hibernate schema operations to the catalog tables. */
public final class SsbkptSchemaFilterProvider implements SchemaFilterProvider {
    private static final Set<String> TABLES = Set.of("ssbkptpais", "ssbkptempresa", "ssbkptregion",
            "ssbkptciudad", "ssbkptformato", "ssbkptusuario", "ssbkptrol", "ssbkptestablecimiento", "ssbkptcampania",
            "ssbkptcontactocampania", "ssbkptparticipantecampania", "ssbkptusuariorol", "ssbkptrolcapacidad", "ssbkptsucursal");
    private static final SchemaFilter CATALOG = new CatalogFilter(true);
    private static final SchemaFilter NONE = new CatalogFilter(false);

    @Override public SchemaFilter getCreateFilter() { return CATALOG; }
    @Override public SchemaFilter getMigrateFilter() { return CATALOG; }
    @Override public SchemaFilter getValidateFilter() { return CATALOG; }
    @Override public SchemaFilter getDropFilter() { return NONE; }
    @Override public SchemaFilter getTruncatorFilter() { return NONE; }

    private record CatalogFilter(boolean includeCatalog) implements SchemaFilter {
        @Override public boolean includeNamespace(Namespace namespace) { return includeCatalog; }

        @Override public boolean includeTable(Table table) {
            return includeCatalog && table.getName() != null
                    && (table.getSchema() == null || "public".equalsIgnoreCase(table.getSchema()))
                    && TABLES.contains(table.getName().toLowerCase(Locale.ROOT));
        }

        @Override public boolean includeSequence(Sequence sequence) { return false; }
    }
}
