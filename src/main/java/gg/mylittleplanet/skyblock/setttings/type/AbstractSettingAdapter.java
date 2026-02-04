package gg.mylittleplanet.skyblock.setttings.type;

import com.google.gson.*;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.setttings.SettingFactory;
import gg.mylittleplanet.skyblock.setttings.impl.EnumSettings;

import java.lang.reflect.Type;

@MLPJsonAdapter(value = AbstractSetting.class, hierarchy = true)
public class AbstractSettingAdapter implements JsonSerializer<AbstractSetting<?>>, JsonDeserializer<AbstractSetting<?>> {

    @Override
    public JsonElement serialize(AbstractSetting<?> abstractSetting, Type type, JsonSerializationContext ctx) {
        final JsonObject jsonObject = new JsonObject();
        final AbstractSettingImpl impl = abstractSetting.getImpl();
        jsonObject.addProperty("impl", abstractSetting.getImpl().name());

        switch (impl) {
            case ENUM -> {
                final EnumSettings<?> enumSettings = (EnumSettings<?>) abstractSetting;
                jsonObject.add("value", ctx.serialize(abstractSetting.getValue(), enumSettings.getEnumClass()));
                jsonObject.addProperty("clazz", enumSettings.getEnumClass().getName());
            }
            default ->
                    jsonObject.add("value", ctx.serialize(abstractSetting.getValue(), abstractSetting.getImpl().getClazz()));
        }
        return jsonObject;
    }

    @Override
    public AbstractSetting<?> deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();
        final AbstractSettingImpl settingType = AbstractSettingImpl.valueOf(jsonObject.get("impl").getAsString());
        Object value = switch (settingType) {
            case ENUM -> {
                final String className = jsonObject.get("clazz").getAsString();
                final Class<?> enumClass;
                try {
                    enumClass = Class.forName(className);
                } catch (ClassNotFoundException e) {
                    throw new JsonParseException("Enum class not found: " + className, e);
                }
                if (!enumClass.isEnum()) {
                    throw new JsonParseException("Class is not an enum: " + className);
                }
                yield ctx.deserialize(jsonObject.get("value"), enumClass);
            }
            default -> ctx.deserialize(jsonObject.get("value"), settingType.getClazz());
        };
        return SettingFactory.createSetting(settingType, value);
    }
}