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
  final _code = TextEditingController();
  bool _loading = false;

  @override
  void dispose() { _code.dispose(); super.dispose(); }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Verify OTP')),
    body: Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const SizedBox(height: 32),
          Text('Code sent to ${widget.phone}',
              style: const TextStyle(fontSize: 16)),
          const SizedBox(height: 24),
          TextField(
            controller: _code,
            keyboardType: TextInputType.number,
            maxLength: 6,
            decoration: const InputDecoration(hintText: '6-digit code'),
          ),
          const SizedBox(height: 24),
          ElevatedButton(
            onPressed: _loading ? null : _verify,
            child: _loading
                ? const CircularProgressIndicator(color: Colors.white)
                : const Text('Verify'),
          ),
        ],
      ),
    ),
  );

  Future<void> _verify() async {
    if (_code.text.length != 6) return;
    setState(() => _loading = true);
    try {
      await ref.read(authNotifierProvider.notifier)
          .verifyOtp(widget.phone, _code.text, 'WORKER');
      final status = ref.read(workerAuthStatusProvider);
      if (mounted) {
        if (status == WorkerAuthStatus.active) context.go('/home');
        else if (status == WorkerAuthStatus.pendingApproval) context.go('/pending');
        else context.go('/login');
      }
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Invalid code, try again')));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }
}
