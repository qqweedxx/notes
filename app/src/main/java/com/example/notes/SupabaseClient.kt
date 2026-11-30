package com.example.notes

import io.github.jan.supabase.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object Supabase {
    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = "https://xmefplrdnhhwfndiexaf.supabase.co",
            supabaseKey = "sb_publishable_BmyW7m3Jeh6-r7hyfm5QzQ_SU4DbJN2"
        ) {
            // Подключаем модули:
            install(Postgrest)
            install(Auth)
        }
    }
}