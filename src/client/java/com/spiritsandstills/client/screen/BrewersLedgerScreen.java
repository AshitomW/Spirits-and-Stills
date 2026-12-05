package com.spiritsandstills.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class BrewersLedgerScreen extends Screen {
	private static final int BOOK_W = 246;
	private static final int BOOK_H = 186;

	private record Page(String heading, List<String> lines) {
	}

	private static final List<Page> PAGES = List.of(
			new Page("1. Intoxication & Liver Strain", List.of(
					"Hold a Copper Breathalyzer to view the live HUD.",
					"Drinks escalate heavily (each extra sip hits harder):",
					"- 20%+: Heavy sway; 35%+: dizzy look drift.",
					"- 40%+: Stumbles, hops, burps, phantom sounds.",
					"- 65%+: Hotbar slips & butterfingers drops.",
					"- 80%+: Alcohol Poisoning (lethal 85%+, Rift 95%+).",
					"",
					"Chronic Liver Strain causes PERMANENT max-heart",
					"loss (up to -5 Hearts, persists across death!).",
					"Detox Tea & Charcoal Tonic stop further loss;",
					"craft Elixir of Renewal (from Cask Warden's",
					"Heart) to completely reverse permanent damage."
			)),
			new Page("2. Crops, Stomping & Cellars", List.of(
					"Grow Barley, Hops, and Wine Grapes.",
					"Place Barley, Grapes, or Apples into a",
					"Crushing Tub and JUMP on it 3 times to",
					"stomp them into fast-fermenting Mash!",
					"",
					"Ferment inside a Fermentation Barrel:",
					"- Fresh (20s) -> Aged (60s) -> Vintage (120s)",
					"- Place the barrel under a solid roof",
					"  (Cellar) for 2x aging speed and to unlock",
					"  4th-tier Cellar Reserve (180s)!"
			)),
			new Page("3. Copper Stills, Cocktails & Taverns", List.of(
					"Feed Coal, Charcoal, or Pure Ethanol into",
					"a Copper Still to distill Tier 1 drinks",
					"into Bourbon, Vodka, Rum, Absinthe,",
					"Pure Ethanol, or 190-Proof Voidshine.",
					"",
					"Cocktail Shaker: combine 2 drinks +",
					"optional Blaze Powder or Honey/Berries",
					"for Molten Mule, Amber Sunrise, or",
					"Velvet Fang (bad mixes make Gut-Rot!).",
					"Store bottles on Bottle Racks, clink with",
					"friends for Good Company (-50% strain),",
					"or trade with a Brewmaster Villager!"
			)),
			new Page("4. Tavern Food & Combat Tricks", List.of(
					"Tavern Pretzels, Aged Cheese & Greasy Stew",
					"grant Full Stomach (-35% BAC & Strain).",
					"",
					"Molotov Proof Bombs: throw Pure Ethanol",
					"bombs to ignite ground fires and apply",
					"Ethanol-Soaked (targets take 2x fire dmg).",
					"",
					"Fire-Breathing: hold an Ethanol Igniter",
					"while at 30%+ BAC and right-click air to",
					"breathe a scorching cone of flames!"
			)),
			new Page("5. The Fermentia & Cask Warden", List.of(
					"Build a frame of Charred Barrel Staves and light",
					"with Ethanol Igniter (or blackout at 95% BAC).",
					"Water evaporates in this dark twilight realm—",
					"seas & rivers flow with smoky Liquid Alcohol!",
					"",
					"Offer an Ether-Yeast Crystal at a Cask Altar",
					"to face The Cask Warden hallucination boss:",
					"Colossus (Golem), Wither Delirium, Dragon",
					"Delirium & Warden Delirium (Sonic Boom)!",
					"Drops Liver Charm, Eternal Tankard & Heart."
			))
	);

	private int pageIndex = 0;
	private Button prevBtn;
	private Button nextBtn;

	public BrewersLedgerScreen() {
		super(Component.literal("Brewer's Ledger"));
	}

	@Override
	protected void init() {
		int left = (this.width - BOOK_W) / 2;
		int top = (this.height - BOOK_H) / 2;
		int btnY = top + BOOK_H - 26;

		this.prevBtn = addRenderableWidget(Button.builder(Component.literal("< Prev"), b -> {
			if (pageIndex > 0) pageIndex--;
			updateButtons();
		}).bounds(left + 12, btnY, 58, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
				.bounds(left + (BOOK_W - 56) / 2, btnY, 56, 20).build());

		this.nextBtn = addRenderableWidget(Button.builder(Component.literal("Next >"), b -> {
			if (pageIndex < PAGES.size() - 1) pageIndex++;
			updateButtons();
		}).bounds(left + BOOK_W - 70, btnY, 58, 20).build());

		updateButtons();
	}

	private void updateButtons() {
		if (prevBtn != null) prevBtn.active = pageIndex > 0;
		if (nextBtn != null) nextBtn.active = pageIndex < PAGES.size() - 1;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);

		int left = (this.width - BOOK_W) / 2;
		int top = (this.height - BOOK_H) / 2;

		graphics.fill(left - 2, top - 2, left + BOOK_W + 2, top + BOOK_H + 2, 0xFF4A2E1B);
		graphics.fill(left, top, left + BOOK_W, top + BOOK_H, 0xFFF3E5C8);

		Page page = PAGES.get(pageIndex);
		graphics.text(this.font, page.heading(), left + 12, top + 10, 0xFF5A2D0C, false);
		graphics.fill(left + 12, top + 21, left + BOOK_W - 12, top + 22, 0x555A2D0C);

		int y = top + 28;
		for (String line : page.lines()) {
			if (!line.isEmpty()) {
				graphics.text(this.font, line, left + 12, y, 0xFF2B2118, false);
			}
			y += 10;
		}

		String footer = (pageIndex + 1) + " / " + PAGES.size();
		graphics.text(this.font, footer, left + (BOOK_W - font.width(footer)) / 2, top + BOOK_H - 36, 0xFF6B4F35, false);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
