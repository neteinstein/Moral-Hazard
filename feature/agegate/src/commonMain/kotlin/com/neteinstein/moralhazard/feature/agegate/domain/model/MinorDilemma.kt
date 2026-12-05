package com.neteinstein.moralhazard.feature.agegate.domain.model

/**
 * The answers on the page a minor is sent to. Every answer that would let them in refuses to be chosen, each
 * in its own way; only [ComeBackAt18] can actually be picked.
 */
enum class MinorOption(val dodge: Dodge) {
    /** "I'm very mature for my age." Runs away from the finger. */
    Mature(Dodge.RunAway),

    /** "My parents said it's fine." Rewrites itself into something that isn't a way in. */
    ParentsSaidSo(Dodge.Rewrite),

    /** "Just a tiny peek." Shrinks a little more every time, until it's gone. */
    TinyPeek(Dodge.Shrink),

    /** "I'll come back when I'm 18." The only answer that works. */
    ComeBackAt18(Dodge.None),
}

/** How an option avoids being picked. */
enum class Dodge { None, RunAway, Rewrite, Shrink }

/** How many tries it takes for a shrinking option to disappear. */
const val SHRINK_STEPS = 5
