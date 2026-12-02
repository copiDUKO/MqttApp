package com.example.mqttapp

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.*

class MainActivity : AppCompatActivity() {

    private lateinit var client: MqttAndroidClient
    private val serverUri = "tcp://test.mosquitto.org:1883"
    private val topic = "test/topic"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val clientId = MqttClient.generateClientId()
        client = MqttAndroidClient(applicationContext, serverUri, clientId)

        client.setCallback(object : MqttCallback {
            override fun connectionLost(cause: Throwable?) {
                Log.w("MQTT", "Conexión perdida", cause)
            }
            override fun messageArrived(topic: String?, message: MqttMessage?) {
                Log.d("MQTT", "Message: ${message.toString()}")
            }
            override fun deliveryComplete(token: IMqttDeliveryToken?) {
                Log.d("MQTT", "Mensaje entregado")
            }
        })

        connectToBroker()
    }

    private fun connectToBroker() {
        val options = MqttConnectOptions().apply { isCleanSession = true }
        try {
            client.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d("MQTT", "Conectado al broker")
                    subscribeToTopic()
                }
                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.e("MQTT", "Failed to connect", exception)
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    private fun subscribeToTopic() {
        try {
            client.subscribe(topic, 0, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d("MQTT", "Suscrito a $topic")
                    publishMessage("Hola desde Android") // prueba opcional
                }
                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.e("MQTT", "Error al suscribirse", exception)
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    private fun publishMessage(text: String) {
        try {
            val message = MqttMessage(text.toByteArray())
            message.qos = 0
            client.publish(topic, message)
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            client.unregisterResources()
            client.disconnect()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}