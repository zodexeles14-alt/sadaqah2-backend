import 'package:flutter/material.dart';

import '../services/sadaqah_payment_service.dart';

class DonateScreen extends StatefulWidget {
  const DonateScreen({super.key});

  @override
  State<DonateScreen> createState() => _DonateScreenState();
}

class _DonateScreenState extends State<DonateScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameController = TextEditingController();
  final _emailController = TextEditingController();
  final _phoneController = TextEditingController();
  final _amountController = TextEditingController(text: '10000');

  final _paymentService = SadaqahPaymentService();
  bool _isLoading = false;

  static const String _currency = 'NGN';
  static const int? _projectId = 1; // set to null for General Sadaqah

  @override
  void dispose() {
    _nameController.dispose();
    _emailController.dispose();
    _phoneController.dispose();
    _amountController.dispose();
    super.dispose();
  }

  Future<void> _startDonation() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() => _isLoading = true);

    try {
      final amount = double.parse(_amountController.text.trim());
      final name = _nameController.text.trim();
      final email = _emailController.text.trim();
      final phone = _phoneController.text.trim();

      final txRef = await _paymentService.createPendingDonation(
        projectId: _projectId,
        donorName: name,
        donorEmail: email,
        donorPhone: phone,
        amount: amount,
        currency: _currency,
      );

      if (txRef == null) {
        _showMessage('Could not start the donation on the server.');
        return;
      }
      if (!mounted) return;

      final chargeResponse = await _paymentService.launchCheckout(
        context: context,
        txRef: txRef,
        amount: amount,
        currency: _currency,
        donorName: name,
        donorEmail: email,
        donorPhone: phone,
        causeTitle: 'Sadaqah Relief',
      );

      if (chargeResponse == null) {
        _showMessage('Payment cancelled.');
      } else if (chargeResponse.status == 'successful') {
        // The backend marks it completed when Flutterwave calls the webhook.
        _showMessage('Thank you! Payment received (Ref: $txRef).');
      } else {
        _showMessage('Payment status: ${chargeResponse.status ?? "failed"}');
      }
    } catch (e) {
      _showMessage('Error: $e');
    } finally {
      if (mounted) setState(() => _isLoading = false);
    }
  }

  void _showMessage(String text) {
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(text)));
  }

  String? _required(String? v) => (v == null || v.trim().isEmpty) ? 'Required' : null;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Sadaqah Donation')),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Form(
          key: _formKey,
          child: Column(
            children: [
              TextFormField(
                controller: _nameController,
                decoration: const InputDecoration(labelText: 'Full name'),
                validator: _required,
              ),
              TextFormField(
                controller: _emailController,
                keyboardType: TextInputType.emailAddress,
                decoration: const InputDecoration(labelText: 'Email'),
                validator: (v) =>
                    (v == null || !v.contains('@')) ? 'Enter a valid email' : null,
              ),
              TextFormField(
                controller: _phoneController,
                keyboardType: TextInputType.phone,
                decoration: const InputDecoration(labelText: 'Phone (+256...)'),
                validator: _required,
              ),
              TextFormField(
                controller: _amountController,
                keyboardType: TextInputType.number,
                decoration: const InputDecoration(labelText: 'Amount (UGX)'),
                validator: (v) {
                  final n = double.tryParse(v?.trim() ?? '');
                  return (n == null || n <= 0) ? 'Enter an amount above 0' : null;
                },
              ),
              const SizedBox(height: 24),
              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: _isLoading ? null : _startDonation,
                  child: Text(_isLoading ? 'Processing...' : 'Donate'),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
