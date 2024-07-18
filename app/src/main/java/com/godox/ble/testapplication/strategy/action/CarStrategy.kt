package com.godox.ble.testapplication.strategy.action

import com.godox.ble.testapplication.strategy.impl.Strategy

class CarStrategy : Strategy {
    override fun onAction(): String {
        return "开车出去玩"
    }
}