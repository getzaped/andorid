package com.orblabs.zaped.network.api

object ApiEndpoints {
    // Auth specs per the issue
    const val SIGN_IN_EMAIL = "/api/auth/sign-in/email"
    const val SIGN_UP_EMAIL = "/api/auth/sign-up/email"
    const val SIGN_IN_SOCIAL = "/api/auth/sign-in/social"
    const val SIGN_OUT = "/api/auth/sign-out"
    const val GET_SESSION = "/api/auth/get-session"
    const val GET_CALENDAR_EVENTS = "/v1/calendar/events"
    const val POST_CALENDAR_EVENTS = "/v1/calendar/events"
    const val DELETE_CALENDAR_EVENTS = "/v1/calendar/events"
    const val PATCH_CALENDAR_EVENTS = "/v1/calendar/events"
    const val GET_TODOS = "/v1/todos"
    const val CALENDAR_CONNECTIONS = "/v1/calendar/connections"
    const val CALENDAR_CONNECTIONS_COMPLETE = "/v1/calendar/connections/complete"
}