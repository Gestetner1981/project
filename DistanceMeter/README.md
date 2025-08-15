# DistanceMeter

Android app that estimates distance to a ground point in view using device pitch and user-provided camera height.

How it works:
- Uses CameraX to show camera preview
- Uses rotation vector sensor to obtain device pitch (degrees)
- Assumes the crosshair is aimed at the ground; computes distance = height / tan(pitch)

Notes:
- This is a heuristic. Accuracy depends on holding the phone steady and aiming at the ground intersection point.
- For measuring to arbitrary objects in 3D, consider ARCore depth API or SceneView.

Build & Run:
1. Open the `DistanceMeter` folder in Android Studio (Giraffe+ recommended)
2. Sync Gradle
3. Run on a real device (sensors and camera required)

Usage:
- Enter your camera height from ground (in meters)
- Aim the crosshair at the ground point you want to measure to
- Read live distance at the top; tap Measure to hold the value