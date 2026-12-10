package com.example.capillaflix

import android.os.SystemClock
import android.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource

/** Debug-only trace of the public PTV stream to compare failed and successful loads. */
@UnstableApi
internal class PtvTraceDataSourceFactory(private val factory: DefaultHttpDataSource.Factory) : DataSource.Factory {
    override fun createDataSource(): DataSource {
        val source = factory.createDataSource()
        return object : DataSource by source {
            override fun open(dataSpec: DataSpec): Long {
                val start = SystemClock.elapsedRealtime()
                val path = dataSpec.uri.buildUpon().clearQuery().build()
                Log.i("PtvNetwork", "OPEN $path flags=${dataSpec.flags} position=${dataSpec.position} length=${dataSpec.length}")
                try {
                    val result = source.open(dataSpec)
                    Log.i("PtvNetwork", "OK ${source.responseCode} $path ms=${SystemClock.elapsedRealtime() - start}")
                    return result
                } catch (e: HttpDataSource.InvalidResponseCodeException) {
                    Log.e("PtvNetwork", "HTTP ${e.responseCode} $path ms=${SystemClock.elapsedRealtime() - start} deny=${e.headerFields.entries.firstOrNull { it.key.equals("x-deny-reason", ignoreCase = true) }?.value?.firstOrNull()}")
                    throw e
                }
            }
        }
    }
}

