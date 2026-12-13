package me.senseiwells.glide.minigame.command

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import me.senseiwells.glide.extension.PlayerGlideExtension.Companion.glide
import me.senseiwells.glide.minigame.GlideMinigame
import me.senseiwells.glide.minigame.GlidePhase
import net.casual.arcade.commands.CommandTree
import net.casual.arcade.commands.utils.argument
import net.casual.arcade.commands.utils.literal
import net.casual.arcade.commands.utils.success
import net.casual.arcade.minigame.utils.MinigameUtils.requiresAdminOrPermission
import net.casual.arcade.utils.player.username
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument

class GlideMinigameCommand(private val glide: GlideMinigame): CommandTree<CommandSourceStack> {
    override fun create(buildContext: CommandBuildContext): LiteralArgumentBuilder<CommandSourceStack> {
        return CommandTree.buildLiteral("glide") {
            requiresAdminOrPermission()
            literal("start-ending-round") {
                executes(::startEndingRound)
            }
            literal("end-round") {
                executes(::endRound)
            }
            literal("mark-as-finished") {
                argument("target", EntityArgument.player()) {
                    executes(::markAsFinished)
                }
            }
            literal("restart") {
                executes(::restartGlide)
            }
        }
    }

    private fun startEndingRound(context: CommandContext<CommandSourceStack>): Int {
        this.glide.phases.set(GlidePhase.Ending)
        return context.source.success("Successfully started ending the glide round!")
    }

    private fun endRound(context: CommandContext<CommandSourceStack>): Int {
        this.glide.phases.set(GlidePhase.Finish)
        return context.source.success("Successfully ending the glide round!")
    }

    private fun markAsFinished(context: CommandContext<CommandSourceStack>): Int {
        val target = EntityArgument.getPlayer(context, "target")
        target.glide.collideWithFinishLine()
        this.glide.markPlayerFinished(target)
        return context.source.success("Successfully marked ${target.username} as finished!")
    }

    private fun restartGlide(context: CommandContext<CommandSourceStack>): Int {
        this.glide.restart()
        return context.source.success("Successfully restarted glide!")
    }
}