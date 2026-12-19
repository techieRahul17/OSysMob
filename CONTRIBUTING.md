# Contributing

Thank you for helping. Bug reports, ideas and pull requests are all welcome.

## Make a change

1. Open an issue first if the change is large, so we can agree on the direction.
2. Create a branch from `main`, for example `feature/app-drawer` or `fix/back-button`.
3. Make the change and add tests for it.
4. Run `./gradlew ktlintFormat`, then `./gradlew verify`.
5. Add user-visible changes to [CHANGELOG.md](CHANGELOG.md).
6. Open a pull request.

Start commit messages with a type: `feat`, `fix`, `docs`, `test`, `refactor`, `build` or `ci`.
For example: `feat(home): add app drawer`.

## Definition of done

- Tests are written and `./gradlew verify` passes.
- The change works on an emulator and a real phone.
- It looks right in dark theme and at 200% font size.
- Any new permission is requested only when needed, with a plain-language reason, and is listed in
  [docs/PRIVACY.md](docs/PRIVACY.md).

## Sign your work

Sign off each commit with `git commit -s`. This confirms the
[Developer Certificate of Origin](https://developercertificate.org/): you wrote the change or have the right to submit
it under the project's license.
