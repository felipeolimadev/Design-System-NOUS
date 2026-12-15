package com.kyant.backdrop

/**
 * Thread-confined, bounded LRU of exact shader programs. A caller's label alone
 * is not a shader identity. Mutable shader values must not cross threads.
 * No RenderEffect, bitmap or frame content is cached here.
 */
internal class ShaderProgramCache<T : Any>(private val capacity: Int) {
    init { require(capacity > 0) }

    private data class Program(val name: String, val source: String)
    private val entries = LinkedHashMap<Program, T>(capacity, .75f, true)

    fun obtain(name: String, source: String, create: () -> T): T {
        val program = Program(name, source)
        entries[program]?.let { return it }
        val value = create()
        entries[program] = value
        if (entries.size > capacity) {
            val oldest = entries.entries.iterator()
            oldest.next()
            oldest.remove()
        }
        return value
    }
}
