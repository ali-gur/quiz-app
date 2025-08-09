package com.aligur.quizapp.data;

import androidx.room.TypeConverter;
import org.json.JSONArray;
import org.json.JSONException;

public class OptionsConverter {
    @TypeConverter
    public static String fromOptions(String[] options) {
        if (options == null) return null;
        try {
            return new JSONArray(options).toString();
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    @TypeConverter
    public static String[] toOptions(String data) {
        if (data == null || data.isEmpty()) return new String[0];
        try {
            JSONArray jsonArray = new JSONArray(data);
            String[] result = new String[jsonArray.length()];
            for (int i = 0; i < jsonArray.length(); i++) {
                result[i] = jsonArray.getString(i);
            }
            return result;
        } catch (JSONException e) {
            e.printStackTrace();
            return new String[0];
        }
    }
} 