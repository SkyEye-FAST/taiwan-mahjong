package top.skyeyefast.taiwan

/** Region-independent five-meld structure; flower wins have a separate scoring entry point. */
object TaiwanMahjong {
    @JvmStatic
    fun winningShapes(hand: Hand): List<WinningShape> {
        hand.requireSize(17)
        val c = counts(hand.concealed)
        val result = ArrayList<WinningShape>()
        fun visit(pair: Int, groups: MutableList<Group>) {
            val first = c.indexOfFirst { it != 0 }
            if (first < 0) {
                result += WinningShape(pair, groups)
                return
            }
            // A triplet and a sequence starting at the same kind have only one order.
            if (c[first] >= 3 && groups.lastOrNull()?.kind != first) {
                c[first] -= 3
                groups += Group(GroupType.TRIPLET, first)
                visit(pair, groups)
                groups.removeAt(groups.lastIndex)
                c[first] += 3
            }
            if (first < 27 && first % 9 <= 6 && c[first + 1] > 0 && c[first + 2] > 0) {
                for (k in first..first + 2) c[k]--
                groups += Group(GroupType.SEQUENCE, first)
                visit(pair, groups)
                groups.removeAt(groups.lastIndex)
                for (k in first..first + 2) c[k]++
            }
        }
        for (pair in 0..33) if (c[pair] >= 2) {
            c[pair] -= 2
            visit(pair, ArrayList())
            c[pair] += 2
        }
        return java.util.List.copyOf(result)
    }

    /** Exact minimum missing tiles minus one, respecting copies committed to fixed melds. */
    @JvmStatic
    fun shanten(hand: Hand): Int = Distance.calculate(hand).shanten

    @JvmStatic
    fun waitingTiles(hand: Hand): Set<Int> {
        hand.requireSize(16)
        val owned = counts(hand.concealed + hand.melds.flatMap { it.tiles })
        return java.util.Collections.unmodifiableSet((0..33).filterTo(sortedSetOf()) {
            owned[it] < 4 && winningShapes(hand.withTile(it)).isNotEmpty()
        })
    }

    /** Visible tiles are other, disjoint known copies, not a second copy of this hand's melds. */
    @JvmStatic
    @JvmOverloads
    fun analyze(hand: Hand, visibleTiles: List<Int> = emptyList()): HandAnalysis {
        hand.requireSize(16)
        val known = counts(hand.concealed + hand.melds.flatMap { it.tiles } + visibleTiles)
        val distance = Distance.calculate(hand)
        val effective = (0..33).filter { known[it] < 4 && distance.improvesWith(it) }
            .map { EffectiveTile(it, 4 - known[it]) }
        return HandAnalysis(distance.shanten, effective)
    }

    @JvmStatic
    @JvmOverloads
    fun discards(hand: Hand, visibleTiles: List<Int> = emptyList()): List<DiscardAnalysis> {
        hand.requireSize(17)
        counts(hand.concealed + hand.melds.flatMap { it.tiles } + visibleTiles)
        return java.util.List.copyOf(hand.concealed.distinct().sorted().map { discard ->
            val after = hand.concealed.toMutableList().also { it.remove(discard) }
            DiscardAnalysis(discard, analyze(Hand(after, hand.melds), visibleTiles + discard))
        })
    }
}

/** Rank DP over complete target shapes, not incomplete fragments that may need a fifth copy. */
private class Distance(val shanten: Int, private val improving: Long) {
    fun improvesWith(kind: Int): Boolean = improving and (1L shl kind) != 0L

    // Sequences already started owe copies at this rank and the next one.
    private data class State(val carry: Int, val next: Int, val groups: Int, val pairs: Int)
    private class Step(val from: Int, val to: Int, val copies: Int)

    // The legal transitions depend only on the number of fixed melds and the rank.
    // The last two ranks cannot start sequences, so no debt crosses a suit boundary.
    private class Plan(needed: Int) {
        private var states = listOf(State(0, 0, 0, 0))
        var size = 1
            private set
        val steps = Array(34) { kind ->
            val result = ArrayList<Step>()
            val ids = linkedMapOf<State, Int>()
            for ((from, state) in states.withIndex()) {
                val limit = if (kind < 27 && kind % 9 <= 6) needed - state.groups else 0
                for (sequences in 0..limit) for (triplet in 0..1) for (pair in 0..1) {
                    val groups = state.groups + sequences + triplet
                    val pairs = state.pairs + pair
                    val copies = state.carry + sequences + 3 * triplet + 2 * pair
                    if (groups > needed || pairs > 1 || copies > 4) continue
                    val target = State(state.next + sequences, sequences, groups, pairs)
                    result += Step(from, ids.getOrPut(target) { ids.size }, copies)
                }
            }
            states = ids.keys.toList()
            size = maxOf(size, states.size)
            result.toTypedArray()
        }
        val finish = states.indexOf(State(0, 0, needed, 1))
    }

    companion object {
        private val plans = Array(6, ::Plan)
        private const val INF = 100

        fun calculate(hand: Hand): Distance {
            val concealed = counts(hand.concealed)
            val fixed = hand.fixedCounts()
            val plan = plans[5 - hand.melds.size]
            var costs = IntArray(plan.size) { INF }
            var needs = LongArray(plan.size)
            var nextCosts = IntArray(plan.size)
            var nextNeeds = LongArray(plan.size)
            costs[0] = 0
            for (kind in concealed.indices) {
                nextCosts.fill(INF)
                for (step in plan.steps[kind]) {
                    val cost = costs[step.from]
                    if (cost == INF || step.copies > 4 - fixed[kind]) continue
                    val missing = maxOf(0, step.copies - concealed[kind])
                    val total = cost + missing
                    val best = nextCosts[step.to]
                    if (total > best) continue
                    // A draw improves the minimum iff some optimal target lacks that kind.
                    val mask = needs[step.from] or (if (missing > 0) 1L shl kind else 0L)
                    nextNeeds[step.to] = if (total == best) nextNeeds[step.to] or mask else mask
                    nextCosts[step.to] = total
                }
                val oldCosts = costs
                costs = nextCosts
                nextCosts = oldCosts
                val oldNeeds = needs
                needs = nextNeeds
                nextNeeds = oldNeeds
            }
            check(costs[plan.finish] < INF)
            return Distance(costs[plan.finish] - 1, needs[plan.finish])
        }
    }
}
