import 'package:flutter/material.dart';
import 'core/theme/app_theme.dart';

class CarBroWorkerApp extends StatelessWidget {
  const CarBroWorkerApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Car-bro Worker',
      theme: AppTheme.light,
      home: const Scaffold(
        body: Center(
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(Icons.local_car_wash, size: 64, color: Color(0xFF2E7D32)),
              SizedBox(height: 16),
              Text('Car-bro Worker', style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold)),
              Text('Bootstrap complete ✓', style: TextStyle(color: Colors.grey)),
            ],
          ),
        ),
      ),
    );
  }
}
