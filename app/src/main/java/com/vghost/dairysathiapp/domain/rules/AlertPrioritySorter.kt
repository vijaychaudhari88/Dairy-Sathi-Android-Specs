package com.vghost.dairysathiapp.domain.rules

import com.vghost.dairysathiapp.domain.model.BarnAlert

object AlertPrioritySorter : Comparator<BarnAlert> {
    override fun compare(a: BarnAlert, b: BarnAlert): Int {
        val severityCmp = a.severity.rank.compareTo(b.severity.rank)
        if (severityCmp != 0) return severityCmp
        val dueCmp = a.dueOrExpiryEpochDay.compareTo(b.dueOrExpiryEpochDay)
        if (dueCmp != 0) return dueCmp
        val nameCmp = a.animalName.compareTo(b.animalName)
        if (nameCmp != 0) return nameCmp
        return a.animalId.value.compareTo(b.animalId.value)
    }
}
