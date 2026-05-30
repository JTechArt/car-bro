import 'package:flutter/material.dart';
import 'core/theme/app_theme.dart';

class CarBroApp extends StatelessWidget {
  const CarBroApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Car-bro',
      theme: AppTheme.light,
      home: const Scaffold(
        body: Center(
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(Icons.local_car_wash, size: 64, color: Color(0xFF1E88E5)),
              SizedBox(height: 16),
              Text('Car-bro', style: TextStyle(fontSize: 28, fontWeight: FontWeight.bold)),
              Text('Bootstrap complete ✓', style: TextStyle(color: Colors.grey)),
            ],
          ),
        ),
      ),
    );
  }
}
