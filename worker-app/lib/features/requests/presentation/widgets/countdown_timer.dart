import 'dart:async';
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

class CountdownTimer extends StatefulWidget {
  final int seconds;
  final VoidCallback onExpired;
  const CountdownTimer({super.key, required this.seconds, required this.onExpired});

  @override
  State<CountdownTimer> createState() => _CountdownTimerState();
}

class _CountdownTimerState extends State<CountdownTimer> {
  late int _remaining;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _remaining = widget.seconds;
    _timer = Timer.periodic(const Duration(seconds: 1), (t) {
      if (!mounted) {
        t.cancel();
        return;
      }
      setState(() => _remaining--);
      if (_remaining <= 0) {
        t.cancel();
        widget.onExpired();
      }
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final pct = _remaining / widget.seconds;
    return Stack(
      alignment: Alignment.center,
      children: [
        SizedBox(
          width: 72,
          height: 72,
          child: CircularProgressIndicator(
            value: pct,
            strokeWidth: 6,
            backgroundColor: Colors.grey.shade200,
            color: _remaining > 15 ? AppTheme.primary : AppTheme.error,
          ),
        ),
        Text(
          '$_remaining',
          style: TextStyle(
            fontWeight: FontWeight.bold,
            fontSize: 20,
            color: _remaining > 15 ? AppTheme.textPrimary : AppTheme.error,
          ),
        ),
      ],
    );
  }
}
