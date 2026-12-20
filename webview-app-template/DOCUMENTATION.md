# Documentation

This file is a placeholder for the product owner's expanded reskinning, signing and Play Store guide.

## Configuration
All customer-specific settings belong in `app-config.json`. Do not place secrets in this file.

## Security notes
The template blocks cleartext traffic, mixed content, file/content URL access and unknown URL schemes. Only the HTTPS main host and explicitly allowed hosts are treated as internal. Runtime permissions remain disabled unless enabled in configuration.

## Signing
Use a private upload keystore and GitHub Actions secrets. Never commit keystores or passwords. Keep a secure offline backup.
