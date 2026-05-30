import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:image_picker/image_picker.dart';
import '../../data/evidence_upload_repository.dart';
import '../../../../core/network/dio_client.dart';
import '../../../../core/theme/app_theme.dart';

final _evidenceUrlsProvider = StateProvider.autoDispose<List<String>>((ref) => []);

class EvidenceUploadScreen extends ConsumerStatefulWidget {
  final String orderId;
  const EvidenceUploadScreen({super.key, required this.orderId});

  @override
  ConsumerState<EvidenceUploadScreen> createState() => _State();
}

class _State extends ConsumerState<EvidenceUploadScreen> {
  bool _uploading = false;
  bool _completing = false;

  @override
  Widget build(BuildContext context) {
    final urls = ref.watch(_evidenceUrlsProvider);
    final hasEvidence = urls.isNotEmpty;

    return Scaffold(
      appBar: AppBar(title: const Text('Upload Evidence')),
      body: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Upload Completion Evidence',
              style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18),
            ),
            const SizedBox(height: 4),
            const Text(
              'Required before completing the order',
              style: TextStyle(color: AppTheme.textSecondary),
            ),
            const SizedBox(height: 24),
            GestureDetector(
              onTap: _uploading ? null : _pickFile,
              child: Container(
                height: 120,
                decoration: BoxDecoration(
                  border: Border.all(
                    color: hasEvidence
                        ? AppTheme.success
                        : Colors.grey.shade300,
                    width: 2,
                  ),
                  borderRadius: BorderRadius.circular(12),
                  color: Colors.grey.shade50,
                ),
                child: _uploading
                    ? const Center(child: CircularProgressIndicator())
                    : const Center(
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Icon(
                              Icons.camera_alt_outlined,
                              size: 36,
                              color: Colors.grey,
                            ),
                            SizedBox(height: 8),
                            Text(
                              'Take Photo or Upload Video',
                              style: TextStyle(color: Colors.grey),
                            ),
                          ],
                        ),
                      ),
              ),
            ),
            const SizedBox(height: 16),
            if (urls.isNotEmpty) ...[
              Text(
                '${urls.length} file(s) uploaded',
                style: const TextStyle(
                  color: AppTheme.success,
                  fontWeight: FontWeight.w600,
                ),
              ),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                children: urls
                    .map((_) => Container(
                          width: 72,
                          height: 72,
                          decoration: BoxDecoration(
                            color: AppTheme.success.withOpacity(0.1),
                            borderRadius: BorderRadius.circular(8),
                            border: Border.all(
                              color: AppTheme.success.withOpacity(0.3),
                            ),
                          ),
                          child: const Icon(
                            Icons.check_circle_outline,
                            color: AppTheme.success,
                            size: 32,
                          ),
                        ))
                    .toList(),
              ),
            ],
            const Spacer(),
            ElevatedButton(
              onPressed: hasEvidence && !_completing ? _completeOrder : null,
              style: ElevatedButton.styleFrom(
                backgroundColor:
                    hasEvidence ? AppTheme.success : Colors.grey.shade300,
              ),
              child: _completing
                  ? const CircularProgressIndicator(color: Colors.white)
                  : Text(
                      hasEvidence ? 'Complete Wash' : 'Upload evidence first',
                      style: TextStyle(
                        color: hasEvidence
                            ? Colors.white
                            : Colors.grey.shade600,
                      ),
                    ),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _pickFile() async {
    final picker = ImagePicker();
    final file = await picker.pickImage(source: ImageSource.camera);
    if (file == null) return;
    setState(() => _uploading = true);
    try {
      final repo = ref.read(evidenceUploadRepositoryProvider);
      final filename =
          'evidence-${DateTime.now().millisecondsSinceEpoch}.jpg';
      final uploadUrl = await repo.getUploadUrl(widget.orderId, filename);
      await repo.uploadFile(uploadUrl, File(file.path));
      final storedUrl = uploadUrl.split('?').first;
      await repo.registerEvidenceUrl(widget.orderId, storedUrl);
      ref.read(_evidenceUrlsProvider.notifier).state = [
        ...ref.read(_evidenceUrlsProvider),
        storedUrl,
      ];
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context)
            .showSnackBar(SnackBar(content: Text('Upload failed: $e')));
      }
    } finally {
      if (mounted) setState(() => _uploading = false);
    }
  }

  Future<void> _completeOrder() async {
    setState(() => _completing = true);
    try {
      await ref.read(dioClientProvider).patch(
            '/api/orders/${widget.orderId}/status',
            data: {'status': 'COMPLETED'},
          );
      if (mounted) context.go('/rate-client/${widget.orderId}');
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context)
            .showSnackBar(SnackBar(content: Text('$e')));
      }
    } finally {
      if (mounted) setState(() => _completing = false);
    }
  }
}
