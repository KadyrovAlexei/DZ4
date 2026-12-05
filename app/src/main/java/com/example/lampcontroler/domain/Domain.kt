package com.example.lampcontroler.domain


import javax.inject.Inject

data class LampState(
    val isOn: Boolean,
    val brightness: Int,
    val color: String
)

interface LampRepository {
    suspend fun getState(): LampState
    suspend fun setPower(isOn: Boolean): LampState
    suspend fun setBrightness(value: Int): LampState
    suspend fun setColor(color: String): LampState
}

class GetLampStateUseCase @Inject constructor(private val repo: LampRepository) {
    suspend operator fun invoke() = repo.getState()
}

class SetPowerUseCase @Inject constructor(private val repo: LampRepository) {
    suspend operator fun invoke(isOn: Boolean) = repo.setPower(isOn)
}

class SetBrightnessUseCase @Inject constructor(private val repo: LampRepository) {
    suspend operator fun invoke(value: Int) = repo.setBrightness(value)
}

class SetColorUseCase @Inject constructor(private val repo: LampRepository) {
    suspend operator fun invoke(color: String) = repo.setColor(color)
}