package gg.mylittleplanet.skyblock.setttings.type;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.setttings.SettingFactory;

import java.lang.reflect.Type;

@MLPJsonAdapter(value = AbstractSetting.class, hierarchy = true)
public class AbstractSettingAdapter implements JsonSerializer<AbstractSetting<?>>, JsonDeserializer<AbstractSetting<?>> {

    @Override
    public JsonElement serialize(AbstractSetting<?> abstractSetting, Type type, JsonSerializationContext ctx) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("impl", abstractSetting.getImpl().name());
        jsonObject.add("value", ctx.serialize(abstractSetting.getValue(), abstractSetting.getImpl().getClazz()));
        return jsonObject;
    }

    @Override
    public AbstractSetting<?> deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();
        final AbstractSettingImpl settingType = AbstractSettingImpl.valueOf(jsonObject.get("impl").getAsString());
        final Object value = ctx.deserialize(jsonObject.get("value"), settingType.getClazz());
        return SettingFactory.createSetting(settingType, value);
    }
}