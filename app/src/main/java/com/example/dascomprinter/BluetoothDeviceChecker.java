package com.example.dascomprinter;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.util.Log;

import java.util.Set;

public class BluetoothDeviceChecker {


    private static final String TAG = "BluetoothDeviceChecker";
    private BluetoothAdapter bluetoothAdapter;

    public BluetoothDeviceChecker() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        // Check if Bluetooth is supported and enabled
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            Log.e(TAG, "Bluetooth is not available or not enabled.");
        }
    }

    // Check if a device with the specified address is paired
    public boolean isDevicePaired(String deviceAddress) {
        if (bluetoothAdapter == null) {
            Log.e(TAG, "Bluetooth adapter is not initialized.");
            return false;
        }

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : pairedDevices) {
            if (device.getAddress().equals(deviceAddress)) {
                Log.d(TAG, "Device found in paired devices: " + device.getName());
                return true;
            }
        }
        Log.d(TAG, "Device not found in paired devices.");
        return false;
    }


}
