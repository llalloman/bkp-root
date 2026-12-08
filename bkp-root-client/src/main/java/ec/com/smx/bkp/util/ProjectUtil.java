package ec.com.smx.bkp.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.com.smx.bkp.exception.BkpRootRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.PropertyUtils;

import java.lang.reflect.InvocationTargetException;

/**
 * ProjectUtil.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Slf4j
public final class ProjectUtil {

    /**
     * Constructor.
     */
    private ProjectUtil() {
    }

    /**
     * Transform to entity.
     *
     * @param source object
     * @param targetType Class type
     * @return entity
     */
    public static <T> T convert(Object source, Class<T> targetType) {
        try {
            T entity = targetType.getDeclaredConstructor().newInstance();
            PropertyUtils.copyProperties(entity, source);
            return entity;
        } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException
                | InstantiationException e) {
            throw new BkpRootRuntimeException("Error convert", e);
        }
    }

    /**
     * Transform to entity.
     *
     * @param source object
     * @param targetType Class type
     * @return entity
     */
    public static <T> T convert(Object source, Class<T> targetType, ObjectMapper objectMapper) {
        try {
            return objectMapper.readValue(objectMapper.writeValueAsString(source), targetType);
        } catch (JsonProcessingException e) {
            throw new BkpRootRuntimeException("Error convert", e);
        }
    }
}
