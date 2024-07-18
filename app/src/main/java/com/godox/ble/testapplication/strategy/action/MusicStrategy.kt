package com.godox.ble.testapplication.strategy.action

import com.godox.ble.testapplication.strategy.impl.Strategy

class MusicStrategy : Strategy {
    override fun onAction(): String {
        return "听歌啦"
    }
}