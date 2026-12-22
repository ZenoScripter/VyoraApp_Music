package com.zenoscripter.vyora.architecture.mobius

data class VyoraNext<Model, Effect>(
    val model: Model,
    val effects: Set<Effect> = emptySet()
) {
    companion object {
        fun <Model, Effect> next(model: Model): VyoraNext<Model, Effect> = VyoraNext(model)

        fun <Model, Effect> dispatch(model: Model, vararg effects: Effect): VyoraNext<Model, Effect> =
            VyoraNext(model, effects.toSet())
    }
}

fun interface VyoraInit<Model, Effect> {
    fun init(model: Model): VyoraNext<Model, Effect>
}

fun interface VyoraUpdate<Model, Event, Effect> {
    fun update(model: Model, event: Event): VyoraNext<Model, Effect>
}

fun interface VyoraViewMapper<Model, ViewData> {
    fun map(model: Model): ViewData
}
