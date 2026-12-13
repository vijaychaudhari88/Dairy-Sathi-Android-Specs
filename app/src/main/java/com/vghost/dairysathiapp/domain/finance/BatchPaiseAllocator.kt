package com.vghost.dairysathiapp.domain.finance

object BatchPaiseAllocator {
    fun split(totalCostPaise: Long, count: Int): List<Long> {
        require(totalCostPaise >= 0L) { "totalCostPaise must be >= 0" }
        require(count > 0) { "count must be > 0" }
        val base = totalCostPaise / count
        val rem = (totalCostPaise % count).toInt()
        return List(count) { idx -> if (idx < rem) base + 1L else base }
    }
}
