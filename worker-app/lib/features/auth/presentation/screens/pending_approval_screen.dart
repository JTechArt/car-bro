import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

class PendingApprovalScreen extends StatelessWidget {
  const PendingApprovalScreen({super.key});

  @override
  Widget build(BuildContext context) => Scaffold(
    body: SafeArea(
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Container(
              width: 80, height: 80,
              decoration: BoxDecoration(
                color: AppTheme.warning.withOpacity(0.15),
                shape: BoxShape.circle,
              ),
              child: const Icon(Icons.hourglass_empty, color: AppTheme.warning, size: 40),
            ),
            const SizedBox(height: 32),
            const Text('Application Under Review',
                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 22),
                textAlign: TextAlign.center),
            const SizedBox(height: 16),
            Text(
              "We're reviewing your application. This usually takes up to 24 hours. "
              "You'll receive a notification once approved.",
              textAlign: TextAlign.center,
              style: TextStyle(color: AppTheme.textSecondary, height: 1.6),
            ),
          ],
        ),
      ),
    ),
  );
}
