package com.rainai.app

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.realtime.Realtime

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://seoxqoqjhbwhwdygugwz.supabase.co",
        supabaseKey = "sb_publishable_U1e2UY5sZ3J-a4JdnH4XkQ_vAKUOwvh"
    ) {
        install(Postgrest)
        install(Auth)
        install(Realtime)
    }
}