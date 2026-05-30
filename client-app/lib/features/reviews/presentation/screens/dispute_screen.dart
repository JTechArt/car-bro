import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:image_picker/image_picker.dart';
import '../../data/review_repository.dart';
import '../../../../core/theme/app_theme.dart';

const _reasons = ['SCRATCH_DAMAGE', 'INCOMPLETE_JOB', 'NO_SHOW', 'OTHER'];
const _reasonLabels = ['Scratch / Damage', 'Incomplete Job', 'No-show', 'Other'];

class DisputeScreen extends ConsumerStatefulWidget {
  final String orderId;
  const DisputeScreen({super.key, required this.orderId});
  @override
  ConsumerState<DisputeScreen> createState() => _DisputeScreenState();
}

class _DisputeScreenState extends ConsumerState<DisputeScreen> {
  String? _reason;
  final _descController = TextEditingController();
  final List<String> _evidenceUrls = [];
  bool _loading = false;

  @override
  void dispose() { _descController.dispose(); super.dispose(); }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Open Dispute')),
    body: SingleChildScrollView(
      padding: const EdgeInsets.all(24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text('Reason', style: TextStyle(fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          DropdownButtonFormField<String>(
            value: _reason,
            items: List.generate(_reasons.length, (i) => DropdownMenuItem(
              value: _reasons[i], child: Text(_reasonLabels[i]))),
            onChanged: (v) => setState(() => _reason = v),
            decoration: const InputDecoration(hintText: 'Select reason'),
          ),
          const SizedBox(height: 16),
          const Text('Evidence (required — min 1)', style: TextStyle(fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          GestureDetector(
            onTap: _pickEvidence,
            child: Container(
              height: 100,
              decoration: BoxDecoration(
                border: Border.all(color: Colors.grey.shade300, width: 2),
                borderRadius: BorderRadius.circular(12),
                color: Colors.grey.shade50,
              ),
              child: const Center(
                child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [
                  Icon(Icons.camera_alt_outlined, color: Colors.grey, size: 32),
                  SizedBox(height: 8),
                  Text('Upload Photo / Video', style: TextStyle(color: Colors.grey)),
                ]),
              ),
            ),
          ),
          if (_evidenceUrls.isNotEmpty) ...[
            const SizedBox(height: 8),
            Text('${_evidenceUrls.length} file(s) ready', style: const TextStyle(color: AppTheme.success)),
          ],
          const SizedBox(height: 16),
          TextField(
            controller: _descController, maxLines: 4,
            decoration: const InputDecoration(hintText: 'Describe the issue (optional)'),
          ),
          const SizedBox(height: 32),
          ElevatedButton(
            onPressed: _reason == null || _evidenceUrls.isEmpty || _loading ? null : _submit,
            style: ElevatedButton.styleFrom(backgroundColor: AppTheme.error),
            child: _loading
                ? const CircularProgressIndicator(color: Colors.white)
                : const Text('Submit Dispute'),
          ),
        ],
      ),
    ),
  );

  Future<void> _pickEvidence() async {
    final picker = ImagePicker();
    final file = await picker.pickImage(source: ImageSource.gallery);
    if (file != null) {
      setState(() => _evidenceUrls.add('https://s3/evidence-${DateTime.now().millisecondsSinceEpoch}.jpg'));
    }
  }

  Future<void> _submit() async {
    setState(() => _loading = true);
    try {
      await ref.read(reviewRepositoryProvider).openDispute(widget.orderId, _reason!, _evidenceUrls, _descController.text);
      if (mounted) { ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text("Dispute submitted."))); context.go('/home'); }
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    } finally { if (mounted) setState(() => _loading = false); }
  }
}
