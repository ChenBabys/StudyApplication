package com.godox.ble.studyapplication.strategy.action

import com.godox.ble.studyapplication.strategy.impl.Strategy

class CarStrategy : Strategy {
    override fun onAction(): String {
        return "开车出去玩"
    }
}