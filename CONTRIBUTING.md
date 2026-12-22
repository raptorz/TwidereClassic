# Contributing to TwidereClassic

TwidereClassic is maintained by [@raptorz](https://github.com/raptorz) with a focus on bug fixes and Android compatibility.

## Development

Base changes on the `master` branch and submit pull requests to [raptorz/TwidereClassic](https://github.com/raptorz/TwidereClassic). The fork uses JDK 17 and the Gradle wrapper; see the [README](README.md#build-locally) for the current Android SDK and build requirements.

Build the F-Droid debug variant to check changes:

```sh
./gradlew :twidere:assembleFdroidDebug
```

Run the relevant tests when changing application behavior. For bug reports, include the TwidereClassic version/build variant, Android version, device model and reproduction steps. Use the [issue template](ISSUE_TEMPLATE.md) and [project issue tracker](https://github.com/raptorz/TwidereClassic/issues).
