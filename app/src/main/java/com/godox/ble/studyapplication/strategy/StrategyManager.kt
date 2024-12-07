package com.godox.ble.studyapplication.strategy

import com.godox.ble.studyapplication.strategy.action.CarStrategy
import com.godox.ble.studyapplication.strategy.action.MusicStrategy
import com.godox.ble.studyapplication.strategy.action.PrintStrategy
import com.godox.ble.studyapplication.strategy.action.WriteStrategy
import com.godox.ble.studyapplication.strategy.impl.Strategy

/**
 * 策略管理器
 */
class StrategyManager {

    private val stgMap: MutableMap<String,Strategy> = mutableMapOf()

    init {
        stgMap[Type.Car.name] = CarStrategy()
        stgMap[Type.Music.name] = MusicStrategy()
        stgMap[Type.Print.name] = PrintStrategy()
        stgMap[Type.Write.name] = WriteStrategy()
    }


    fun doAction(strType:String): String{
        val stg = this.stgMap[strType] ?: return "strategy is not found"
        return stg.onAction()
    }


    enum class Type{
        Car, Music, Print, Write
    }

}