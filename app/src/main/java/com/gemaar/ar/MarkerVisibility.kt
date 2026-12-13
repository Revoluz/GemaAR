package com.gemaar.ar

import com.google.ar.core.TrackingState

/**
 * Marker dianggap terlihat selama ARCore masih melaporkan
 * `TrackingState.TRACKING`.
 *
 * Marker GemaAR adalah gambar diam (kartu cetak). Panduan ARCore
 * "Augmented Images developer guide for Android" (bagian *Supporting different
 * use cases*) menyatakan bahwa untuk fixed image pose valid saat
 * `TrackingState == TRACKING`; `TrackingMethod` diabaikan.
 *
 * `LAST_KNOWN_POSE` tetap `TRACKING` dan pose terakhirnya masih valid. Kalau
 * kondisi ini dianggap hilang, model disembunyikan padahal marker masih
 * terlihat — persis kedipan yang dilaporkan di A25.
 *
 * https://developers.google.com/ar/develop/java/augmented-images/guide
 */
internal fun isMarkerVisible(trackingState: TrackingState?): Boolean =
    trackingState == TrackingState.TRACKING
