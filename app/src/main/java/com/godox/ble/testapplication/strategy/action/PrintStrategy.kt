package com.godox.ble.testapplication.strategy.action

import com.godox.ble.testapplication.strategy.impl.Strategy

class PrintStrategy : Strategy {
    override fun onAction(): String {
        return "去你妈的，输出"
    }
}