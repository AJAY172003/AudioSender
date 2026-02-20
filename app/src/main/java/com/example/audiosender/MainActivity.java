package com.example.audiosender;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import com.google.android.material.textfield.TextInputEditText;
import android.media.audiofx.AcousticEchoCanceler;
import android.media.AudioTrack;
import com.google.android.material.button.MaterialButton;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class MainActivity extends AppCompatActivity {
    TextInputEditText ipAddress;
    MaterialButton btnSend, btnReceive;
    private boolean isSending = true;
    boolean isRunning = true;
    private String receiverIp = "192.168.86.7"; // change this
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ipAddress = findViewById(R.id.ipAddress);
        btnSend = findViewById(R.id.btnSend);
        btnReceive = findViewById(R.id.btnReceive);
        btnSend.setOnClickListener(v -> {
            receiverIp = ipAddress.getText().toString();
            startAudioStreaming();
        });
        btnReceive.setOnClickListener(v -> {

            startReceiving();

        });

    }
    private void startAudioStreaming() {

        new Thread(() -> {
            try {
                int sampleRate = 44100;

                int bufferSize = AudioRecord.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT);

                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions(
                            this,
                            new String[]{Manifest.permission.RECORD_AUDIO},
                            100
                    );

                    return;
                }
                AudioRecord recorder = new AudioRecord(
                        MediaRecorder.AudioSource.MIC,
                        sampleRate,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferSize);

                byte[] buffer = new byte[bufferSize];

                DatagramSocket socket = new DatagramSocket();
                InetAddress address = InetAddress.getByName(receiverIp);
                AudioManager audioManager =
                        (AudioManager) getSystemService(AUDIO_SERVICE);

                audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
                audioManager.setSpeakerphoneOn(true);


                if (AcousticEchoCanceler.isAvailable()) {
                    AcousticEchoCanceler aec =
                            AcousticEchoCanceler.create(recorder.getAudioSessionId());
                    if (aec != null) {
                        aec.setEnabled(true);
                    }
                }
                recorder.startRecording();

                while (isSending) {
                    int read = recorder.read(buffer, 0, buffer.length);

                    DatagramPacket packet =
                            new DatagramPacket(buffer, read, address, 5000);

                    socket.send(packet);
                }

                recorder.stop();
                recorder.release();
                socket.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startAudioStreaming();
                Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show();

            } else {
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    public void startReceiving(){
        new Thread(() -> {
            try {
                int sampleRate = 44100;

                int bufferSize = AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT);

                AudioTrack audioTrack = new AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferSize,
                        AudioTrack.MODE_STREAM);

                DatagramSocket socket = new DatagramSocket(5000);

                byte[] buffer = new byte[bufferSize];
                DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                audioTrack.play();

                while(isRunning) {
                    Log.d("running","running");
                    socket.receive(packet);
                    audioTrack.write(packet.getData(), 0, packet.getLength());
                }
                audioTrack.stop();
                audioTrack.release();
                socket.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}