package com.example.prakiraancuacabmkg;

import android.content.Context;
import android.graphics.Bitmap;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.bumptech.glide.Registry;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.module.AppGlideModule;

import java.io.InputStream;

@GlideModule
public class BmkgGlideModule extends AppGlideModule {

    @Override
    public void registerComponents(@NonNull Context context, @NonNull Glide glide,
                                   @NonNull Registry registry) {
        // BMKG kini menyajikan ikon cuaca dalam format SVG; Glide butuh decoder tambahan
        registry.append(InputStream.class, Bitmap.class, new SvgBitmapDecoder(glide.getBitmapPool()));
    }
}
