package com.trimascension.lore;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;

import java.util.List;

/**
 * Generates lore book ItemStacks (Written Books) for each trim boss.
 * Each book contains 2-3 pages of narrative lore about the boss.
 */
public class LoreBooks {

    /**
     * Creates a Written Book lore item for the given trim ID.
     *
     * @param trimId the lowercase trim identifier (e.g. "eye", "sentry", "tide")
     * @return a Written Book ItemStack with the appropriate lore, or an empty stack if unknown
     */
    public static ItemStack createLoreBook(String trimId) {
        LoreEntry entry = getEntry(trimId);
        if (entry == null) return ItemStack.EMPTY;

        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);

        net.minecraft.world.item.component.WrittenBookContent content =
            new net.minecraft.world.item.component.WrittenBookContent(
                Filterable.passThrough(entry.title()),
                entry.author(),
                0,
                entry.pages().stream()
                    .map(p -> Filterable.<Component>passThrough(Component.literal(p)))
                    .toList(),
                true
            );

        book.set(DataComponents.WRITTEN_BOOK_CONTENT, content);
        return book;
    }

    // -------------------------------------------------------------------------
    // Internal data record
    // -------------------------------------------------------------------------

    private record LoreEntry(String title, String author, List<String> pages) {}

    private static LoreEntry getEntry(String trimId) {
        return switch (trimId.toLowerCase()) {
            case "eye" -> new LoreEntry(
                "Fragment of Power: The Watcher",
                "The Forgers",
                List.of(
                    "The Watcher saw all — until it saw too much.\n\nIn its endless vigil it catalogued every star, every creature, every secret buried beneath the earth.",
                    "But omniscience has a cost. The visions multiplied beyond reason, flooding a mind never built to hold them.\n\nIt became the very thing it feared: a force of pure, uncontrolled destruction.",
                    "Now it guards the Eye Trim with beams of pure destruction — an eternal warning that some knowledge should never be sought."
                )
            );
            case "sentry" -> new LoreEntry(
                "Fragment of Power: The Eternal Guard",
                "The Forgers",
                List.of(
                    "The Eternal Guard stood at the gates of a kingdom long forgotten.\n\nIt knew no rest, no hunger, no fear. Only duty.",
                    "Centuries passed. The kingdom crumbled. The people it protected turned to dust and memory.\n\nAnd still the Guard remained, standing vigil over rubble.",
                    "To challenge it is to challenge loyalty itself — a force that outlasted every king who commanded it and every enemy that dared approach."
                )
            );
            case "tide" -> new LoreEntry(
                "Fragment of Power: The Leviathan Core",
                "The Forgers",
                List.of(
                    "Deep beneath the oldest ocean, an empire once thrived. Its people shaped coral into cities and commanded the tides as easily as breathing.",
                    "At the heart of their civilization pulsed the Leviathan Core — a living engine of oceanic power.\n\nIts currents could crush ships and drown armies without effort.",
                    "The empire sank. The Core remained. Now it waits in the deep, commanding water itself, hungry for the day a worthy challenger descends."
                )
            );
            case "vex" -> new LoreEntry(
                "Fragment of Power: The Broken Mage",
                "The Forgers",
                List.of(
                    "She had a name once, but that name dissolved when she shattered herself.\n\nThe Broken Mage sought power beyond mortal limits, and found it — at a terrible price.",
                    "In tearing through the veil between worlds she split her own soul into dozens of vex spirits: fragments of will, each carrying a shard of her fury.",
                    "They obey no master but rage. To face them is to face her scattered mind, replaying the moment of her breaking across an eternity of screaming."
                )
            );
            case "snout" -> new LoreEntry(
                "Fragment of Power: The Piglin Warlord",
                "The Forgers",
                List.of(
                    "In the age before bastions, the Nether was chaos. Scattered tribes warred endlessly for gold and dominion.\n\nThen the Warlord rose.",
                    "Through blood, cunning, and a berserker charge that could shatter obsidian walls, he united the scattered clans under one banner of golden conquest.",
                    "He never fell in battle. He was sealed away by those who feared what a unified Nether might become.\n\nHis rage has only grown since."
                )
            );
            case "rib" -> new LoreEntry(
                "Fragment of Power: The Wither Remnant",
                "The Forgers",
                List.of(
                    "When a Wither is destroyed, its skulls scatter and its body disintegrates.\n\nMost believed nothing remained.",
                    "The Wither Remnant proved them wrong.\n\nIt is what persists when the skulls are stripped away — pure decay in skeletal form, the concentrated essence of withering death.",
                    "It does not hunt. It does not scheme. It simply radiates death in all directions, an inevitability given bones and hunger."
                )
            );
            case "spire" -> new LoreEntry(
                "Fragment of Power: The Frost Titan",
                "The Forgers",
                List.of(
                    "It was not born from winter — it was born from the convergence of a thousand winters.\n\nEach freeze, each blizzard, each glacier contributed to its awakening.",
                    "The Frost Titan walks slowly, deliberately. There is no need for haste.\n\nWhere it steps, frost blooms. Where it lingers, permafrost swallows the ground.",
                    "The world remembers ice when the Titan is near — not the seasonal frost, but the deep, ancient cold that preceded the first sunrise."
                )
            );
            case "dune" -> new LoreEntry(
                "Fragment of Power: The Sand Revenant",
                "The Forgers",
                List.of(
                    "He was a king whose name his own court erased. They feared his knowledge of forbidden desert magic, and so they buried him alive in the dunes.",
                    "He did not die. The sands absorbed his rage and preserved his body in amber heat, feeding him power across centuries of silent fury.",
                    "Now the Sand Revenant rises from beneath without warning, striking from the earth itself.\n\nHis revenge is patient, thorough, and absolute."
                )
            );
            case "coast" -> new LoreEntry(
                "Fragment of Power: The Ancient Turtle",
                "The Forgers",
                List.of(
                    "It has no birth story. The Ancient Turtle has simply always been — a constant presence in the oldest waters, outliving every civilization that built upon its shores.",
                    "Its shell has weathered eons of war, magic, and catastrophe. Weapons shatter against it. Spells slide off like rain.\n\nPatience is its greatest weapon.",
                    "To defeat it requires patience beyond mortal measure — to outlast a creature that has outlasted everything."
                )
            );
            case "ward" -> new LoreEntry(
                "Fragment of Power: The Deep Warden",
                "The Forgers",
                List.of(
                    "In the deepest dark, where light is a foreign concept and sound carries for miles, the Warden was not born — it was carved.\n\nCarved from the screams of all who wandered into the void and never returned.",
                    "It hears all. It sees nothing. This is its strength, not its weakness.\n\nVision is a distraction. Sound tells every truth that eyes conceal.",
                    "Its strike ignores all armor, carrying the sonic weight of a thousand last breaths compressed into a single devastating impact."
                )
            );
            case "wild" -> new LoreEntry(
                "Fragment of Power: The Heart of the Forest",
                "The Forgers",
                List.of(
                    "It is a common mistake to believe forests are passive. Every root is a nerve, every canopy a thought.\n\nThe Heart of the Forest is the mind behind all of it.",
                    "It was given rage the day the first axe fell. That rage has compounded across every felled tree, every burned grove, every corrupted meadow.",
                    "Its roots reach deeper than any mine. You will not find the Heart by searching — it will find you, when the forest decides you have trespassed enough."
                )
            );
            case "silence" -> new LoreEntry(
                "Fragment of Power: The Void Stalker",
                "The Forgers",
                List.of(
                    "There are no legends of the Void Stalker — not because it is unknown, but because none who encountered it survived to tell stories.",
                    "It exists between moments: in the pause between a heartbeat, in the space between a breath.\n\nYou will not see it until it has already struck.",
                    "You will not hear it at all. Silence is not its weapon — silence is its nature, its home, the medium through which it moves without resistance."
                )
            );
            case "host" -> new LoreEntry(
                "Fragment of Power: The Blaze King",
                "The Forgers",
                List.of(
                    "Every flame in the Nether is a subject of the Blaze King.\n\nIt did not seize a throne — it ignited one, fusing magma and ash into a seat of absolute authority.",
                    "Its fire is not elemental. Common fire warms and destroys.\n\nThe Blaze King's fire is wrath made manifest: a focused, intelligent fury that seeks out defiance and consumes it entirely.",
                    "Approach its throne and you will understand the difference between burning and being unmade."
                )
            );
            case "wayfinder" -> new LoreEntry(
                "Fragment of Power: The Lost Navigator",
                "The Forgers",
                List.of(
                    "The Lost Navigator once charted paths between dimensions, opening corridors where none existed and mapping territories no living being had walked.",
                    "It grew too ambitious. It opened a door it could not close and stepped into a dimension with no exit.\n\nNow it wanders endlessly through folded space.",
                    "In its wandering it rearranges reality, hoping to find its way home — and the terrain it shapes and reshapes is both its prison and its weapon."
                )
            );
            case "shaper" -> new LoreEntry(
                "Fragment of Power: The Worldbreaker",
                "The Forgers",
                List.of(
                    "Most warriors bring weapons to battle. The Worldbreaker brings the battlefield itself.\n\nIt does not fight — it reshapes.",
                    "Mountains become walls. Valleys become traps. Every feature of the terrain is a tool waiting for a purpose.\n\nThe earth is both its weapon and its shield.",
                    "To face the Worldbreaker is to fight on ground it has already decided is yours to lose."
                )
            );
            case "raiser" -> new LoreEntry(
                "Fragment of Power: The Stone Colossus",
                "The Forgers",
                List.of(
                    "The Forgers built many guardians, but the Stone Colossus was their greatest work.\n\nCrafted over a century from the densest bedrock, it was meant to protect their most sacred vaults.",
                    "When the Forgers fell to forces unknown, every other guardian crumbled with them.\n\nThe Stone Colossus continued to serve — because it had no concept of an order to stop.",
                    "It raises pillars of earth with each footstep, instinctively fortifying any ground it claims.\n\nIt does not mourn its makers. It simply guards."
                )
            );
            case "bolt" -> new LoreEntry(
                "Fragment of Power: The Stormforged Sentinel",
                "The Forgers",
                List.of(
                    "The storm was never a force of nature. Every lightning strike that split a tree, every thunderclap that rattled foundations — it was practice.",
                    "The Stormforged Sentinel was the culmination of that practice: a weapon built from the fury of ten thousand lightning strikes, given form and purpose.",
                    "It does not move at normal speed — it dashes on currents of overdrive electricity, arriving at the point of impact before the thunder that follows it."
                )
            );
            case "flow" -> new LoreEntry(
                "Fragment of Power: The Flow Architect",
                "The Forgers",
                List.of(
                    "Time does not move forward. It flows — and like all flows, it can be bent, redirected, and pooled in eddies where seconds stretch into hours.",
                    "The Flow Architect understood this before any other being.\n\nIt built corridors through time as other architects build corridors through stone: with patience and precision.",
                    "In its temporal field, opponents find their reactions delayed, their movements sluggish.\n\nTime is not a river here — it is a trap, and the Architect built it perfectly."
                )
            );
            default -> null;
        };
    }
}
