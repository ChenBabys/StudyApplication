package com.godox.ble.studyapplication.strategy.action

import com.godox.ble.studyapplication.strategy.impl.Strategy

class MusicStrategy : Strategy {
    override fun onAction(): String {
        return "听歌啦"
    }
}