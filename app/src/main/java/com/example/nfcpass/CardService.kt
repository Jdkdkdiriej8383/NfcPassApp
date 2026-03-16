package com.example.nfcpass

import android.content.Context
import android.nfc.cardemulation.HostApduService
import android.os.Bundle

class CardService : HostApduService() {

    // AID из apdu_service.xml — должен совпадать
    private val SELECT_APDU = byteArrayOf(
        0x00, 0xA4, 0x04, 0x00, 0x07,
        0xF0.toByte(), 0x39, 0x41, 0x48, 0x14, 0x81, 0x00
    )

    // Ответ при успешном выборе
    private val SELECT_RESPONSE = byteArrayOf(0x00) // Успешно
    private val UNKNOWN_COMMAND = byteArrayOf(0x6F, 0x00) // Ошибка

    override fun processCommandApdu(commandApdu: ByteArray, extras: Bundle?): ByteArray {
        if (Arrays.equals(commandApdu, SELECT_APDU)) {
            // Карта выбрана — можно считать это "пропуском"
            return SELECT_RESPONSE
        }
        return UNKNOWN_COMMAND
    }

    override fun onDeactivated(reason: Int) {
        // Логика при отключении (например, оторвали от считывателя)
    }
}
