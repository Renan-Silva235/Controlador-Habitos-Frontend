package com.renansilva235.controlador_habitos.data.remote.enums

enum class HabitSortOrder(val param: String?) {
    RECENT(null),
    OLDEST("antigos"),
    AZ("az"),
    ZA("za")
}