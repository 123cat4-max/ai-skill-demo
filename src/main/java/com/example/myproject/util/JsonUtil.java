package com.example.myproject.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.lark.oapi.core.utils.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * @author zhouxy
 * @date 2026年04月07日 下午2:48
 */
public class JsonUtil {

    private static final Logger log = LoggerFactory.getLogger(JsonUtil.class);
    private static ObjectMapper objectMapper = getObjectMapper("yyyy-MM-dd HH:mm:ss");

    public JsonUtil() {
    }

    public static ObjectMapper getObjectMapper(String dateFormat) {
        ObjectMapper objectMapper = ((JsonMapper.Builder)((JsonMapper.Builder)((JsonMapper.Builder)((JsonMapper.Builder)((JsonMapper.Builder)((JsonMapper.Builder)JsonMapper.builder().serializationInclusion(JsonInclude.Include.NON_NULL)).disable(new DeserializationFeature[]{DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES})).enable(new DeserializationFeature[]{DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY})).enable(new DeserializationFeature[]{DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT})).enable(new JsonParser.Feature[]{JsonParser.Feature.ALLOW_SINGLE_QUOTES})).enable(new JsonParser.Feature[]{JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES})).enable(new JsonReadFeature[]{JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS}).build();
        if (Strings.isNotEmpty(dateFormat)) {
            objectMapper.setDateFormat(new SimpleDateFormat(dateFormat));
        }

        return objectMapper;
    }

    public static <T> T parse(String json, Class<T> clazz) {
        if (Strings.isEmpty(json)) {
            return null;
        } else {
            try {
                return objectMapper.readValue(json, clazz);
            } catch (Exception var3) {
                Exception e = var3;
                log.error("Parse json string to object error", e);
                return null;
            }
        }
    }

    public static <T> T parse(String json, TypeReference<T> typeReference) {
        if (Strings.isEmpty(json)) {
            return null;
        } else {
            try {
                return objectMapper.readValue(json, typeReference);
            } catch (Exception var3) {
                Exception e = var3;
                log.error("Parse json string to object error", e);
                return null;
            }
        }
    }

    public static <T> List<T> parseList(String json, Class<T> clazz) {
        if (Strings.isEmpty(json)) {
            return null;
        } else {
            JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, clazz);

            try {
                return (List)objectMapper.readValue(json, type);
            } catch (Exception var4) {
                Exception e = var4;
                log.error("Parse json list string to object list error", e);
                return null;
            }
        }
    }

    public static <T> T parse(String json, Class<?> collectionClass, Class<?>... elementClasses) {
        if (Strings.isEmpty(json)) {
            return null;
        } else {
            JavaType type = objectMapper.getTypeFactory().constructParametricType(collectionClass, elementClasses);

            try {
                return objectMapper.readValue(json, type);
            } catch (IOException var5) {
                IOException e = var5;
                log.error("Parse json collection string to object list error", e);
                return null;
            }
        }
    }

    public static String toJsonString(Object object) {
        if (object == null) {
            return null;
        } else {
            try {
                return objectMapper.writeValueAsString(object);
            } catch (Exception var2) {
                Exception e = var2;
                log.error("Object to json string error", e);
                return null;
            }
        }
    }

    public static String toNullDateJsonString(Object object) {
        if (object == null) {
            return null;
        } else {
            try {
                return getObjectMapper((String)null).writeValueAsString(object);
            } catch (Exception var2) {
                Exception e = var2;
                log.error("Object to json string error", e);
                return null;
            }
        }
    }

    public static String getNodeValue(String json, String attrs) {
        if (!Strings.isEmpty(json) && !Strings.isEmpty(attrs)) {
            try {
                JsonNode node = objectMapper.readTree(json);
                return getNodeValue(node, attrs);
            } catch (Exception var3) {
                Exception e = var3;
                log.error("Get json string node value error", e);
                return null;
            }
        } else {
            return null;
        }
    }

    public static String getNodeValue(JsonNode node, String attrs) {
        int index = attrs.indexOf(46);
        if (index == -1) {
            return node != null && node.get(attrs) != null ? node.get(attrs).asText() : null;
        } else {
            String s1 = attrs.substring(0, index);
            String s2 = attrs.substring(index + 1);
            return getNodeValue(node.get(s1), s2);
        }
    }
}
