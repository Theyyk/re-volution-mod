"""Negative tests prove the dependency checks reject accidental boundary violations."""
import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location('architecture', Path(__file__).with_name('check-architecture.py'))
architecture = importlib.util.module_from_spec(spec)
spec.loader.exec_module(architecture)


class ArchitectureGuardTest(unittest.TestCase):
    def test_invalid_dependencies_are_rejected(self):
        cases = [
            ('client/Screen.java', 'com.example.revolution.persistence.MongoPlayerRepository'),
            ('rune/definition/Definition.java', 'com.example.revolution.rune.state.RuneInventory'),
            ('rune/rules/Rules.java', 'net.minecraft.world.World'),
            ('player/repository/PlayerRepository.java', 'org.bson.Document'),
            ('player/service/PlayerService.java', 'com.example.revolution.lifecycle.ServerLifecycle'),
            ('mob/service/MobService.java', 'net.minecraftforge.event.entity.living.LivingHurtEvent'),
            ('rune/state/RuneState.java', 'com.example.revolution.player.repository.PlayerRepository'),
            ('network/ActionPacket.java', 'com.example.revolution.rune.service.RuneActionService'),
            ('commands/AdminCommand.java', 'com.example.revolution.player.repository.PlayerRepository'),
            ('player/PlayerJoinHandler.java', 'net.minecraft.client.Minecraft'),
        ]
        for path, dependency in cases:
            with self.subTest(path=path, dependency=dependency):
                self.assertTrue(architecture.violations(path, f'import {dependency};\nclass Example {{}}'))

    def test_permitted_boundaries(self):
        self.assertFalse(architecture.violations('rune/service/RuneService.java',
                         'import com.example.revolution.player.repository.PlayerRepository;\nclass Example {}'))
        self.assertFalse(architecture.violations('rune/state/RuneState.java',
                         'import com.example.revolution.rune.rules.RuneProgression;\nclass Example {}'))

    def test_mutable_static_state_and_raw_sends_are_rejected(self):
        self.assertTrue(architecture.violations('rune/service/RuneService.java',
                        'class Example {\n    private static Map<String, Long> cache = new HashMap<>();\n}'))
        self.assertTrue(architecture.violations('player/service/SyncService.java',
                        'class Example { void send() { NetworkHandler.INSTANCE.sendTo(packet, player); } }'))

    def test_root_is_bootstrap_only(self):
        self.assertTrue(architecture.violations('RandomManager.java', 'class RandomManager {}'))
        self.assertFalse(architecture.violations('RevolutionMod.java', 'class RevolutionMod {}'))

    def test_mastery_refresh_exchange_layout_regression(self):
        screen = (Path(__file__).resolve().parents[2] /
                  'src/main/java/com/example/revolution/client/MasteryGuiScreen.java').read_text(
                      encoding='utf-8')
        layout = screen.split('public void refreshButtons()', 1)[1].split(
            'private static boolean contains(', 1)[0]
        # Explicit button identity: sizing Refresh must never mutate Exchange.
        self.assertIn('GuiButton refresh = new GuiButton(20,', layout)
        self.assertIn('buttonList.add(refresh);', layout)
        self.assertIn('GuiButton exchange = new GuiControls.PanelButton(30,', layout)
        self.assertIn('buttonList.add(exchange);', layout)
        self.assertLess(layout.index('buttonList.add(refresh);'),
                        layout.index('GuiButton exchange ='))
        self.assertNotIn('buttonList.get(buttonList.size() - 1)', layout)
        # Stable header hitbox; the footer is on a separate row for active runs.
        self.assertIn('x + w - 95, y + 8, 85, 18, "Обмен"', layout)
        self.assertIn('active ? footerY - 26 : footerY', layout)
        self.assertIn('refresh.x = x + w - refresh.width - 9;', layout)
        self.assertIn('refresh.width = Math.min(100, Math.max(60, w - premiumWidth - 27));', layout)
        # At supported panel widths, Premium/Refresh rectangles do not overlap.
        for w in (175, 200, 260, 360, 520):
            premium_width = min(180, max(65, w - 120))
            refresh_width = min(100, max(60, w - premium_width - 27))
            premium_right = 9 + premium_width
            refresh_left = w - refresh_width - 9
            self.assertGreaterEqual(refresh_left, premium_right)
            self.assertLessEqual(refresh_left + refresh_width, w - 9)


    def test_exchange_localization_contract(self):
        root = Path(__file__).resolve().parents[2]
        screen = (root / 'src/main/java/com/example/revolution/client/RunExchangeGuiScreen.java').read_text(encoding='utf-8')
        catalogs = []
        for language in ('ru_ru', 'en_us'):
            source = (root / f'src/main/resources/assets/revolution/lang/{language}.lang').read_text(encoding='utf-8')
            pairs = [line.split('=', 1) for line in source.splitlines()
                     if line.startswith('revolution.exchange.')]
            keys = [key for key, _ in pairs]
            self.assertEqual(len(keys), len(set(keys)), language)
            catalogs.append(dict(pairs))
        self.assertEqual(set(catalogs[0]), set(catalogs[1]))
        offers = ('pet_slot_fragments', 'coins_fragments', 'rune_dust_fragments',
                  'shards_fragments', 'coins_crystals', 'rune_dust_crystals', 'shards_crystals')
        responses = ('APPLIED', 'UNKNOWN_OFFER', 'DISABLED', 'LOCKED', 'NO_ACTIVE_RUN',
                     'STALE_RUN', 'INSUFFICIENT_FRAGMENTS', 'INSUFFICIENT_CRYSTALS',
                     'SLOT_LIMIT', 'INVALID_TARGET', 'UNKNOWN_ACTION', 'REPLAY_REJECTED',
                     'INVALID_REQUEST', 'SERVER_ERROR')
        for catalog in catalogs:
            for offer in offers:
                self.assertTrue(catalog.get('revolution.exchange.offer.' + offer))
            for result in responses:
                self.assertTrue(catalog.get('revolution.exchange.response.' + result.lower()))
            for name in ('confirm', 'buy', 'refresh', 'back', 'locked', 'no_run',
                         'active', 'waiting', 'page', 'balance', 'server', 'armed'):
                self.assertTrue(catalog.get('revolution.exchange.' + name))
        self.assertIn('I18n.format(key, args)', screen)
        self.assertIn('request("purchase", offer.offerId)', screen)
        self.assertIn('RunExchangeClientState.pending()', screen)
        self.assertIn('state.runId.equals(armedRun)', screen)
        self.assertNotIn('line(e.offerId +', screen)
        self.assertNotIn('line("Сервер: " + state.response', screen)

    def test_resource_text_is_portable_and_binary_stays_exact(self):
        self.assertEqual(architecture.resource_digest('moss_turtle.palette.txt', b'palette\r\n'),
                         architecture.resource_digest('moss_turtle.palette.txt', b'palette\n'))
        self.assertEqual(architecture.resource_digest('pack.mcmeta', b'{}\r\n'),
                         architecture.resource_digest('pack.mcmeta', b'{}\n'))
        self.assertNotEqual(architecture.resource_digest('font.otf', b'font\r\n'),
                            architecture.resource_digest('font.otf', b'font\n'))


if __name__ == '__main__':
    unittest.main()
