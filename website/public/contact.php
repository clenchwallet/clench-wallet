<?php
declare(strict_types=1);

// Keep the mailbox and short-lived rate counters outside the document root.
const CONTACT_DIR = __DIR__ . '/../clench-contact';
ini_set('display_errors', '0');
header('Cache-Control: private, no-store');
header('Content-Type: text/html; charset=UTF-8');
header('X-Robots-Tag: noindex');
header('X-Content-Type-Options: nosniff');
header("Content-Security-Policy: default-src 'none'; style-src 'self'; img-src 'self'; form-action 'self'; base-uri 'none'; frame-ancestors 'none'");

function finishContact(): void
{
    header('Location: /contact.html#sent', true, 303);
    exit;
}

function contactError(int $status, string $reason, string $message = '', string $reply = ''): void
{
    http_response_code($status);
    $html = file_get_contents(__DIR__ . '/contact.html');
    if ($html === false || strpos($html, '<!-- contact-feedback -->') === false) {
        echo 'Unable to send. Please go back and try again later.';
        exit;
    }
    $escape = static function (string $text): string {
        return htmlspecialchars($text, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
    };
    // One pass: text supplied by the sender must never become template markup.
    echo strtr($html, [
        '<!-- contact-feedback -->' => '<p role="alert" class="contact-error">' . $escape($reason) . '</p>',
        '</textarea>' => $escape($message) . '</textarea>',
        'id="reply"' => 'id="reply" value="' . $escape($reply) . '"',
    ]);
    exit;
}

function reserveContactSlot(string $address): bool
{
    $file = fopen(CONTACT_DIR . '/limits.json', 'c+');
    if (!$file || !flock($file, LOCK_EX)) {
        throw new RuntimeException('Contact counter unavailable');
    }
    try {
        $now = time();
        $contents = stream_get_contents($file);
        $entries = $contents === '' ? [] : json_decode($contents, true, 8, JSON_THROW_ON_ERROR);
        $recent = [];
        $count = 0;
        foreach ($entries as [$timestamp, $fingerprint]) {
            if ($timestamp <= $now - 3600) {
                continue;
            }
            $recent[] = [$timestamp, $fingerprint];
            if ($timestamp > $now - 900 && $fingerprint === hash('sha256', $timestamp . ':' . $address)) {
                $count++;
            }
        }
        if ($count >= 3 || count($recent) >= 30) {
            return false;
        }
        $recent[] = [$now, hash('sha256', $now . ':' . $address)];
        $data = json_encode($recent, JSON_THROW_ON_ERROR);
        if (!rewind($file) || fwrite($file, $data) !== strlen($data)
            || !ftruncate($file, strlen($data)) || !fflush($file)) {
            throw new RuntimeException('Contact counter write failed');
        }
        return true;
    } finally {
        fclose($file);
    }
}

$recipient = trim((string)@file_get_contents(CONTACT_DIR . '/recipient.txt'));
if (!filter_var($recipient, FILTER_VALIDATE_EMAIL) || !is_callable('mail') || !is_writable(CONTACT_DIR)) {
    contactError(503, 'The form is temporarily unavailable. Please try again later.');
}
if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') {
    header('Location: /contact.html', true, 303);
    exit;
}
if (isset($_SERVER['HTTP_ORIGIN']) &&
    !in_array($_SERVER['HTTP_ORIGIN'], ['https://clench.net', 'https://www.clench.net'], true)) {
    contactError(403, 'Please use the contact form on Clench.net.');
}
if ((int)($_SERVER['CONTENT_LENGTH'] ?? 0) > 65536 || !empty($_FILES)) {
    contactError(413, 'Please send a text message of up to 4,000 characters.');
}
if (($_POST['website'] ?? '') !== '') {
    finishContact();
}
$message = $_POST['message'] ?? '';
$reply = $_POST['reply'] ?? '';
if (!is_string($message) || !is_string($reply)) {
    contactError(400, 'Please check your message and try again.');
}
$message = str_replace(["\r\n", "\r"], "\n", trim($message));
if ($message === '' || !preg_match('/\A.{1,4000}\z/us', $message) || strpos($message, "\0") !== false) {
    contactError(422, 'Enter a message of up to 4,000 characters.', $message, $reply);
}
if ($reply !== '' && (strlen($reply) > 254 || preg_match('/[\x00-\x20\x7f]/', $reply)
    || !filter_var($reply, FILTER_VALIDATE_EMAIL))) {
    contactError(422, 'Check your email address or leave it blank.', $message, $reply);
}

try {
    if (!reserveContactSlot($_SERVER['REMOTE_ADDR'] ?? 'unknown')) {
        header('Retry-After: 900');
        contactError(429, 'Please try again later.', $message, $reply);
    }
    $headers = [
        'From' => 'Clench Wallet website <' . $recipient . '>',
        'MIME-Version' => '1.0',
        'Content-Type' => 'text/plain; charset=UTF-8',
        'Content-Transfer-Encoding' => 'base64',
    ];
    if ($reply !== '') {
        $headers['Reply-To'] = $reply;
    }
    if (mail($recipient, 'Clench Wallet contact form', chunk_split(base64_encode($message)), $headers)) {
        finishContact();
    }
} catch (Throwable $error) {
    // Never expose server details or log submitted content.
}
contactError(503, 'We couldn’t send your message. Please try again later.', $message, $reply);
