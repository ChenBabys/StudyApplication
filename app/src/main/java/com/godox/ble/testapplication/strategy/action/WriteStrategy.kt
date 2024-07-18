package com.godox.ble.testapplication.strategy.action

import com.godox.ble.testapplication.strategy.impl.Strategy

class WriteStrategy : Strategy {
    override fun onAction(): String {
        return "去你妈的，写"
    }
}