package com.example.lampcontroler.data

import com.example.lampcontroler.domain.LampRepository
import com.example.lampcontroler.domain.LampState
import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import javax.inject.Inject

data class ColorDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("type") val type: String = "",
    @SerializedName("color") val color: String = ""
)

interface LampApiService {
    @GET("state/")
    suspend fun getState(): Boolean

    @POST("state/on")
    suspend fun turnOn(): Boolean

    @POST("state/off")
    suspend fun turnOff(): Boolean

    @GET("brightness/current")
    suspend fun getBrightness(): Int

    @POST("brightness/")
    suspend fun setBrightness(@Query("level") level: Int): Boolean

    @GET("color/current")
    suspend fun getColor(): ColorDto

    @POST("color/")
    suspend fun setColor(@Query("color") color: String): Boolean
}

class LampRepositoryImpl @Inject constructor(private val api: LampApiService) : LampRepository {
    override suspend fun getState(): LampState {
        val isOn = api.getState()
        val brightness = api.getBrightness()
        val colorDto = api.getColor()
        return LampState(isOn, brightness, colorDto.color)
    }

    override suspend fun setPower(isOn: Boolean): LampState {
        if (isOn) api.turnOn() else api.turnOff()
        return getState()
    }

    override suspend fun setBrightness(value: Int): LampState {
        api.setBrightness(value)
        return getState()
    }

    override suspend fun setColor(color: String): LampState {
        api.setColor(color)
        return getState()
    }
}