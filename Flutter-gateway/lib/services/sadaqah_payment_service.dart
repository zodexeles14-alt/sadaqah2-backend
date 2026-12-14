import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutterwave_standard/flutterwave.dart';
import 'package:http/http.dart' as http;

import '../config/app_config.dart';

class SadaqahPaymentService {
  /// Registers a pending donation on the backend and returns its transaction reference,
  /// or null if the server refused it.
  Future<String?> createPendingDonation({
    int? projectId,
    required String donorName,
    required String donorEmail,
    required String donorPhone,
    required double amount,
    required String currency,
  }) async {
    final uri = Uri.parse('${AppConfig.backendBaseUrl}/api/donations');
    final txRef = 'SDQ-${DateTime.now().millisecondsSinceEpoch}';

    final response = await http
        .post(
          uri,
          headers: {'Content-Type': 'application/json'},
          body: jsonEncode({
            'projectId': projectId,
            'donorName': donorName,
            'donorEmail': donorEmail,
            'donorPhone': donorPhone,
            'amount': amount,
            'currency': currency,
            'paymentGateway': 'flutterwave',
            'transactionId': txRef,
          }),
        )
        .timeout(const Duration(seconds: 20));

    if (response.statusCode == 201 || response.statusCode == 200) {
      return txRef;
    }
    return null;
  }

  Future<ChargeResponse?> launchCheckout({
    required BuildContext context,
    required String txRef,
    required double amount,
    required String currency,
    required String donorName,
    required String donorEmail,
    required String donorPhone,
    required String causeTitle,
  }) async {
    if (AppConfig.flutterwavePublicKey.isEmpty) {
      throw StateError(
          'FLW_PUBLIC_KEY is missing. Run with: flutter run --dart-define-from-file=env.json');
    }

    final customer = Customer(
      name: donorName,
      phoneNumber: donorPhone,
      email: donorEmail,
    );

    final flutterwave = Flutterwave(
      publicKey: AppConfig.flutterwavePublicKey,
      currency: currency,
      amount: amount.toStringAsFixed(0),
      txRef: txRef,
      customer: customer,
      paymentOptions: 'mobilemoneyuganda, card',
      customization: Customization(
        title: 'Sadaqah',
        description: causeTitle,
      ),
      redirectUrl: 'https://example.com/sadaqah/callback', // TODO: your real callback URL
      isTestMode: AppConfig.isTestMode,
    );

    return await flutterwave.charge(context);
  }
}
