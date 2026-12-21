<?php

declare(strict_types=1);

require dirname(__DIR__) . '/vendor/autoload.php';

use Velt\Native\Ui\UiDocument;
use Velt\Native\Ui\UiNodeFactory;

$document = new UiDocument(
    UiNodeFactory::column(
        'hello-screen',
        'hello-screen',
        [],
        [
            UiNodeFactory::text('hello-title', 'hello-title', ['text' => 'Hello World !']),
            UiNodeFactory::text('welcome-message', 'welcome-message', ['text' => 'Bienvenue dans VeltPHP']),
            UiNodeFactory::divider('hello-divider', 'hello-divider'),
            UiNodeFactory::text(
                'mobile-message',
                'mobile-message',
                ['text' => 'Ma première application Android avec VeltPHP'],
            ),
        ],
        ['role' => 'main', 'label' => 'Application Hello World'],
    ),
);

$json = $document->toJson();
$outputPath = $argv[1] ?? null;

if ($outputPath === null) {
    echo $json, PHP_EOL;
    return;
}

$outputDirectory = dirname($outputPath);
if (!is_dir($outputDirectory) && !mkdir($outputDirectory, 0777, true) && !is_dir($outputDirectory)) {
    throw new RuntimeException(sprintf('Unable to create UI asset directory: %s', $outputDirectory));
}

if (file_put_contents($outputPath, $json . PHP_EOL) === false) {
    throw new RuntimeException(sprintf('Unable to write UI asset: %s', $outputPath));
}

fwrite(STDOUT, sprintf("UI document written to %s\n", $outputPath));
