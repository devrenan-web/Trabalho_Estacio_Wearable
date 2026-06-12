package com.example.listadetarefas;

import android.app.Activity;
import android.content.Intent;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;

public class MainActivity extends Activity {

    private AudioManager audioManager;
    private AudioHelper audioHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        audioHelper = new AudioHelper(this);
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);

        // Verifica se tem alto-falante
        boolean temAltoFalante = audioHelper.audioOutputAvailable(
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
        );

        // Verifica se tem fone Bluetooth
        boolean temBluetooth = audioHelper.audioOutputAvailable(
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
        );

        Log.d("AUDIO", "Alto-falante: " + temAltoFalante);
        Log.d("AUDIO", "Bluetooth: " + temBluetooth);

        // Se não tiver nenhuma saída, abre configurações Bluetooth
        if (!temAltoFalante && !temBluetooth) {
            abrirBluetoothSettings();
        }

        // Fica monitorando quando fone conecta/desconecta
        audioManager.registerAudioDeviceCallback(new AudioDeviceCallback() {
            @Override
            public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
                if (audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    Log.d("AUDIO", "Fone Bluetooth conectado!");
                }
            }

            @Override
            public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
                if (!audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    Log.d("AUDIO", "Fone Bluetooth desconectado!");
                }
            }
        }, null);
    }

    private void abrirBluetoothSettings() {
        Intent intent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("EXTRA_CONNECTION_ONLY", true);
        intent.putExtra("EXTRA_CLOSE_ON_CONNECT", true);
        intent.putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 1);
        startActivity(intent);
    }
}