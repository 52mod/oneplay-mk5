package com.example.oneplaymk5.spike;

interface IShortVideoKey {
    boolean isCurrent();
    boolean prepareSkip(String packageName, boolean exclusive);
}
