package com.example.gaminggear;

import android.content.Context;
import android.util.Log;

import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.module.AppGlideModule;
import com.bumptech.glide.request.RequestOptions;

@GlideModule
public class MyAppGlideModule extends AppGlideModule {
    
    @Override
    public void applyOptions(Context context, GlideBuilder builder) {
        // Enable logging for debugging
        builder.setLogLevel(Log.DEBUG);
        
        // Set default request options
        RequestOptions requestOptions = new RequestOptions()
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .timeout(10000); // 10 seconds timeout
        
        builder.setDefaultRequestOptions(requestOptions);
    }
    
    @Override
    public boolean isManifestParsingEnabled() {
        return false;
    }
}
