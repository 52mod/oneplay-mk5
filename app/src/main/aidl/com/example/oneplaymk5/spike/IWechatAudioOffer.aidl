package com.example.oneplaymk5.spike;
import android.os.ParcelFileDescriptor;

interface IWechatAudioOffer {
    long currentToken();
    long offer(long token, in ParcelFileDescriptor socket);
    void ended(long token, long attempt);
}
