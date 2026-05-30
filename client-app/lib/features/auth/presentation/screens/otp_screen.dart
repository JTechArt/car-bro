import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/auth_provider.dart';

class OtpScreen extends ConsumerStatefulWidget {
  final String phone;
  const OtpScreen({super.key, required this.phone});
  @override
  ConsumerState<OtpScreen> createState() => _OtpScreenState();
}

class _OtpScreenState extends ConsumerState<OtpScreen> {
  final _otpController = TextEditingController();
  bool _loading = false;
  @override
  void dispose() { _otpController.dispose(); super.dispose(); }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Verify OTP')),
    body: Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        children: [
          const SizedBox(height: 32),
          Text('Code sent to ${widget.phone}', style: const TextStyle(fontSize: 16)),
          const SizedBox(height: 24),
          TextField(controller: _otpController, keyboardType: TextInputType.number, maxLength: 6, decoration: const InputDecoration(hintText: '6-digit code')),
          const SizedBox(height: 24),
          ElevatedButton(
            onPressed: _loading ? null : _verify,
            child: _loading ? const CircularProgressIndicator(color: Colors.white) : const Text('Verify'),
          ),
        ],
      ),
    ),
  );

  Future<void> _verify() async {
    setState(() => _loading = true);
    final success = await ref.read(authNotifierProvider.notifier).verifyOtp(widget.phone, _otpController.text, 'CLIENT');
    if (mounted) {
      if (success) context.go('/home');
      else ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Invalid code, try again')));
    }
    if (mounted) setState(() => _loading = false);
  }
}
