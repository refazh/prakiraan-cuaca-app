package com.example.prakiraancuacabmkg;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.load.Options;
import com.bumptech.glide.load.ResourceDecoder;
import com.bumptech.glide.load.engine.Resource;
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.resource.bitmap.BitmapResource;
import com.caverock.androidsvg.SVG;
import com.caverock.androidsvg.SVGParseException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SvgBitmapDecoder implements ResourceDecoder<InputStream, Bitmap> {

    private static final int ICON_SIZE_PX = 192;
    private static final int MAX_SVG_BYTES = 2 * 1024 * 1024;
    private static final Pattern SVG_CLOSE_TAG =
            Pattern.compile("</svg\\s*>", Pattern.CASE_INSENSITIVE);

    private final BitmapPool bitmapPool;

    public SvgBitmapDecoder(BitmapPool bitmapPool) {
        this.bitmapPool = bitmapPool;
    }

    @Override
    public boolean handles(@NonNull InputStream source, @NonNull Options options) {
        return true;
    }

    @Nullable
    @Override
    public Resource<Bitmap> decode(@NonNull InputStream source, int width, int height,
                                   @NonNull Options options) throws IOException {
        SVG svg;
        try {
            svg = SVG.getFromString(bacaDokumenSvgPertama(source));
        } catch (SVGParseException e) {
            throw new IOException("Gagal membaca SVG", e);
        }

        float documentWidth = svg.getDocumentWidth();
        float documentHeight = svg.getDocumentHeight();
        if (documentWidth <= 0 || documentHeight <= 0) {
            RectF viewBox = svg.getDocumentViewBox();
            if (viewBox != null) {
                documentWidth = viewBox.width();
                documentHeight = viewBox.height();
            }
        }

        int widthPx = ICON_SIZE_PX;
        int heightPx = ICON_SIZE_PX;
        if (documentWidth > 0 && documentHeight > 0) {
            float scale = Math.min(ICON_SIZE_PX / documentWidth, ICON_SIZE_PX / documentHeight);
            widthPx = Math.max(1, Math.round(documentWidth * scale));
            heightPx = Math.max(1, Math.round(documentHeight * scale));
        }

        Bitmap bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888);
        svg.setDocumentWidth(widthPx);
        svg.setDocumentHeight(heightPx);
        svg.renderToCanvas(new Canvas(bitmap));

        return BitmapResource.obtain(bitmap, bitmapPool);
    }

    // Sebagian file SVG BMKG berisi dua dokumen yang digabung; parser hanya menerima satu.
    private static String bacaDokumenSvgPertama(InputStream source) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = source.read(chunk)) != -1) {
            if (buffer.size() + read > MAX_SVG_BYTES) {
                throw new IOException("Ukuran SVG terlalu besar");
            }
            buffer.write(chunk, 0, read);
        }

        String teks = buffer.toString(StandardCharsets.UTF_8.name());
        if (teks.startsWith("\uFEFF")) {
            teks = teks.substring(1);
        }

        Matcher matcher = SVG_CLOSE_TAG.matcher(teks);
        if (matcher.find()) {
            teks = teks.substring(0, matcher.end());
        }
        return teks;
    }
}
