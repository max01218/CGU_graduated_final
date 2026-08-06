# Gaze-Tracking Reading Assistance System

This repository contains my undergraduate capstone project at Chang Gung University. Our team developed an Android reading assistant that estimates where a user is looking and uses the result to support reading interaction. The project received **Second Place in the Information Application category at IISI 2022**.

## What the system does

The Android application captures facial and eye-region images through the front camera. The images are processed to estimate the user's gaze position, and the reading interface uses that position to highlight content or provide a visual prompt.

The complete prototype includes several parts:

- An Android application for camera capture, reading content and user interaction.
- Face and eye-region processing using OpenCV and LBP-based detection.
- Gaze-estimation experiments based on Caffe and iTracker-related research.
- UDP communication between the mobile application and the processing service.
- A thread-pool design for handling image transmission and processing without blocking the user interface.

## My contribution

I worked on integrating the camera pipeline, gaze-estimation workflow and reading interface. A major part of the project was connecting components written with different technologies and keeping the application responsive while image frames were being transmitted and processed.

## Technical flow

```text
Front camera
    → face and eye-region extraction
    → gaze estimation
    → screen coordinate
    → reading highlight or visual reminder
```

## Technology

- Java and Android SDK
- OpenCV
- C and C++
- Caffe / iTracker-based gaze-estimation experiments
- UDP socket communication
- Multithreading and thread pools
- PHP utilities used during early integration tests

## Repository notes

This repository reflects the full development history of the capstone, including Android code, C/C++ prototypes, integration utilities and third-party SDK material used during development. The main value of the project is the end-to-end system integration: camera input, computer-vision processing, network communication and an interactive mobile application.

## Key engineering experience

The project taught me how to divide a computer-vision application into testable components, debug communication between mobile and server-side programs, and manage latency in a near-real-time image-processing workflow. It also strengthened my ability to read research implementations and adapt them to a practical application.
