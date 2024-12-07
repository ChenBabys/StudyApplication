package com.godox.ble.studyapplication.strategy.action

import com.godox.ble.studyapplication.strategy.impl.Strategy

class PrintStrategy : Strategy {
    override fun onAction(): String {
        return "去你妈的，输出"
    }
}