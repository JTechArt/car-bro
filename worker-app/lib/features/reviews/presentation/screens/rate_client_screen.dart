import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../../../core/theme/app_theme.dart';

class StarRatingWidget extends StatefulWidget {
  final int initial;
  final ValueChanged<int> onChanged;
  const StarRatingWidget({super.key, this.initial = 0, required this.onChanged});
  @override
  State<StarRatingWidget> createState() => _StarState();
}

class _StarState extends State<StarRatingWidget> {
  late int _r;
  @override
  void initState() { super.initState(); _r = widget.initial; }
  @override
  Widget build(BuildContext context) => Row(
    mainAxisAlignment: MainAxisAlignment.center,
    children: List.generate(5, (i) => GestureDetector(
      onTap: () { setState(() => _r = i + 1); widget.onChanged(i + 1); },
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 4),
        child: Icon(i < _r ? Icons.star : Icons.star_border, color: Colors.amber, size: 40),
      ),
    )),
  );
}

class RateClientScreen extends ConsumerStatefulWidget {
  final String orderId;
  const RateClientScreen({super.key, required this.orderId});
  @override
  ConsumerState<RateClientScreen> createState() => _State();
}

class _State extends ConsumerState<RateClientScreen> {
  int _rating = 0;
  final _comment = TextEditingController();
  bool _loading = false;

  @override
  void dispose() { _comment.dispose(); super.dispose(); }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Rate the Client')),
    body: Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        children: [
          const SizedBox(height: 16),
          const CircleAvatar(radius: 36, backgroundColor: AppTheme.primary,
              child: Text('A', style: TextStyle(color: Colors.white, fontSize: 24))),
          const SizedBox(height: 12),
          const Text('Ani P.', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
          const SizedBox(height: 24),
          StarRatingWidget(onChanged: (r) => setState(() => _rating = r)),
          const SizedBox(height: 24),
          TextField(controller: _comment, maxLines: 3,
              decoration: const InputDecoration(hintText: 'Optional comment...')),
          const Spacer(),
          ElevatedButton(
            onPressed: _rating == 0 || _loading ? null : _submit,
            child: _loading ? const CircularProgressIndicator(color: Colors.white)
                : const Text('Submit & Finish'),
          ),
          TextButton(onPressed: () => context.go('/home'), child: const Text('Skip')),
        ],
      ),
    ),
  );

  Future<void> _submit() async {
    setState(() => _loading = true);
    await Future.delayed(const Duration(milliseconds: 500));
    if (mounted) context.go('/home');
  }
}
