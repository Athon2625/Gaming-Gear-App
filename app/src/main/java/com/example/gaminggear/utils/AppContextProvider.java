package com.example.gaminggear.utils;

import android.content.Context;

public class AppContextProvider {
    private static Context context;

    public static void setContext(Context ctx) {
        context = ctx.getApplicationContext();
    }

    public static Context getContext() {
        return context;
    }
}
