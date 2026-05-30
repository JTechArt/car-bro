import 'package:connectivity_plus/connectivity_plus.dart';
import 'package:flutter/material.dart';

class OfflineBanner extends StatelessWidget {
  const OfflineBanner({super.key});

  @override
  Widget build(BuildContext context) {
    return StreamBuilder<List<ConnectivityResult>>(
      stream: Connectivity().onConnectivityChanged,
      builder: (context, snapshot) {
        final isOffline = snapshot.data?.every((r) => r == ConnectivityResult.none) ?? false;
        if (!isOffline) return const SizedBox.shrink();
        return Container(
          color: Colors.red,
          padding: const EdgeInsets.symmetric(vertical: 6),
          child: const Center(
            child: Text('No internet connection',
                style: TextStyle(color: Colors.white, fontWeight: FontWeight.w600)),
          ),
        );
      },
    );
  }
}
