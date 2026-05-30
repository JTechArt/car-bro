import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../data/review_repository.dart';
import '../../../../core/theme/app_theme.dart';

class ReviewScreen extends ConsumerStatefulWidget {
  final String orderId;
  final String washerName;
  const ReviewScreen({super.key, required this.orderId, required this.washerName});
  @override
  ConsumerState<ReviewScreen> createState() => _ReviewScreenState();
}

class _ReviewScreenState extends ConsumerState<ReviewScreen> {
  int _rating = 0;
  final _commentController = TextEditingController();
  bool _loading = false;

  @override
  void dispose() { _commentController.dispose(); super.dispose(); }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Rate your washer')),
    body: Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        children: [
          const SizedBox(height: 16),
          CircleAvatar(radius: 36, backgroundColor: AppTheme.primary,
              child: Text(widget.washerName.substring(0, 1),
                  style: const TextStyle(color: Colors.white, fontSize: 24))),
          const SizedBox(height: 12),
          Text(widget.washerName, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 20)),
          const SizedBox(height: 24),
          _StarRating(rating: _rating, onChanged: (r) => setState(() => _rating = r)),
          const SizedBox(height: 24),
          TextField(
            controller: _commentController, maxLines: 3,
            decoration: const InputDecoration(hintText: 'Optional comment...'),
          ),
          const Spacer(),
          ElevatedButton(
            onPressed: _rating == 0 || _loading ? null : _submit,
            child: _loading ? const CircularProgressIndicator(color: Colors.white) : const Text('Submit Review'),
          ),
          TextButton(onPressed: () => context.go('/home'), child: const Text('Skip')),
        ],
      ),
    ),
  );

  Future<void> _submit() async {
    setState(() => _loading = true);
    try {
      await ref.read(reviewRepositoryProvider).submitReview(widget.orderId, _rating, _commentController.text);
      if (mounted) context.go('/home');
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    } finally { if (mounted) setState(() => _loading = false); }
  }
}

class _StarRating extends StatelessWidget {
  final int rating;
  final ValueChanged<int> onChanged;
  const _StarRating({required this.rating, required this.onChanged});

  @override
  Widget build(BuildContext context) => Row(
    mainAxisAlignment: MainAxisAlignment.center,
    children: List.generate(5, (i) => GestureDetector(
      onTap: () => onChanged(i + 1),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 4),
        child: Icon(i < rating ? Icons.star : Icons.star_border, color: Colors.amber, size: 40),
      ),
    )),
  );
}
