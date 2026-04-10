# WriteIt

Proof of concept ciphered notes app

**DISCLAIMER: Do not store sesitive notes within this app unless you want to proceed!** This repo implements an experimental more secure way of storing notes but it is not secure at all (e.g maybe ciphering data using Jetpack Compose states is not properly implemented)

## Features

- Stores the saved notes into the app's private storage within a ciphered (with an internal generated key) file
- Allows importing and exporting a ciphered (with a password) zip file with all the stored notes
- Requests authentication before opening the notes if the app is opened by the first time or the user hides it
- Hides the app from recent apps history if it was hidden before (e.g. tapping home button)
- Pressing recent apps button hides this app preview covering it with a upper black surface. It also ciphers the memory content

## Build

Open this project from Android Studio and try to compile It (I know...)

## Install

Install the compiled app manually or via Android Studio on an Android device (or emulator or whatever)

## Run

Tap the launcher to open this app

## How to use it

Take your time! Is not difficult at all
