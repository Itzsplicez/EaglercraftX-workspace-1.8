package net.minecraft.server;

import com.google.common.collect.Lists;
import net.lax1dude.eaglercraft.v1_8.mojang.authlib.GameProfile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Callable;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.EagUtils;
import net.lax1dude.eaglercraft.v1_8.EaglercraftRandom;
import net.lax1dude.eaglercraft.v1_8.EaglercraftUUID;
import net.lax1dude.eaglercraft.v1_8.futures.FutureTask;
import net.lax1dude.eaglercraft.v1_8.sp.server.EaglerIntegratedServerWorker;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.ServerCommandManager;
import net.minecraft.crash.CrashReport;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S41PacketServerDifficulty;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.IThreadListener;
import net.minecraft.util.ITickable;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Util;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldManager;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldServerMulti;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.demo.DemoWorldServer;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.MathHelper;
import net.minecraft.event.CircuitPlayerEvents;

public abstract class MinecraftServer implements Runnable, ICommandSender, IThreadListener {
public static java.util.HashSet<String> processedChunksTracker;

private final Set<String> joinedFakePlayers = new HashSet<String>();
private int fakeJoinTimer = 0;
private R2Spawner r2Spawner = new R2Spawner();
private int nullSpawnTimer = 0;
private int nullJoinTimer = 0;
	private static final Logger logger = LogManager.getLogger();
	private static MinecraftServer mcServer;
	protected final List<ITickable> playersOnline = Lists.newArrayList();
	protected final ICommandManager commandManager;
	private final EaglercraftRandom random = new EaglercraftRandom();
	private int serverPort = -1;
	public WorldServer[] worldServers;
	private ServerConfigurationManager serverConfigManager;
	protected boolean serverRunning = false;
	private boolean serverStopped;
	private int tickCounter;
	public String currentTask;
	public int percentDone;
	private boolean onlineMode;
	private boolean canSpawnAnimals;
	private boolean canSpawnNPCs;
	private boolean pvpEnabled;
	private boolean allowFlight;
	private String motd;
	private int buildLimit;
	private int maxPlayerIdleMinutes = 0;
	public final long[] tickTimeArray = new long[100];
	public final FarawaySpawner farawaySpawner = new FarawaySpawner();
	public long[][] timeOfLastDimensionTick;
	private String serverOwner;
	private String worldName;
	private boolean isDemo;
	private boolean enableBonusChest;
	private boolean worldIsBeingDeleted;
	private String resourcePackUrl = "";
	private String resourcePackHash = "";
	private boolean serverIsRunning;
	protected long timeOfLastWarning;
	private String userMessage;
	private boolean startProfiling;
	private boolean isGamemodeForced;
	private long nanoTimeSinceStatusRefresh = 0L;
	protected final Queue<FutureTask<?>> futureTaskQueue = new LinkedList<>();
	private Thread serverThread;
	protected long currentTime = getCurrentTimeMillis();
	private boolean paused = false;
	private boolean isSpawnChunksLoaded = false;
    
	
	public MinecraftServer(String worldName) {
		mcServer = this;
		this.worldName = worldName;
		this.commandManager = new ServerCommandManager();
	}

	protected ServerCommandManager createNewCommandManager() {
		return new ServerCommandManager();
	}

	protected abstract boolean startServer() throws IOException;

	protected void convertMapIfNeeded(String worldNameIn) {

	}

	protected synchronized void setUserMessage(String message) {
		this.userMessage = message;
	}

	public synchronized String getUserMessage() {
		return this.userMessage;
	}

	protected void loadAllWorlds(ISaveHandler isavehandler, String s1, WorldSettings worldsettings) {
		this.setUserMessage("menu.loadingLevel");
		this.worldServers = new WorldServer[3];
		this.timeOfLastDimensionTick = new long[this.worldServers.length][100];
		WorldInfo worldinfo = isavehandler.loadWorldInfo();
		if (worldinfo == null) {
			if (this.isDemo() || worldsettings == null) {
				worldsettings = DemoWorldServer.demoWorldSettings;
			}
			worldinfo = new WorldInfo(worldsettings, s1);
		} else {
			worldinfo.setWorldName(s1);
			worldsettings = new WorldSettings(worldinfo);
		}

		if (worldinfo.isOldEaglercraftRandom()) {
			LogManager.getLogger("EaglerMinecraftServer")
					.info("Detected a pre-u34 world, using old EaglercraftRandom implementation for world generation");
		}

		for (int j = 0; j < this.worldServers.length; ++j) {
			byte b0 = 0;
			if (j == 1) {
				b0 = -1;
			}

			if (j == 2) {
				b0 = 1;
			}

			if (j == 0) {
				if (this.isDemo()) {
					this.worldServers[j] = (WorldServer) (new DemoWorldServer(this, isavehandler, worldinfo, b0))
							.init();
				} else {
					this.worldServers[j] = (WorldServer) (new WorldServer(this, isavehandler, worldinfo, b0)).init();
				}

				this.worldServers[j].initialize(worldsettings);
			} else {
				this.worldServers[j] = (WorldServer) (new WorldServerMulti(this, isavehandler, b0,
						this.worldServers[0])).init();
			}

			this.worldServers[j].addWorldAccess(new WorldManager(this, this.worldServers[j]));
		}

		this.serverConfigManager.setPlayerManager(this.worldServers);
		if (this.worldServers[0].getWorldInfo().getDifficulty() == null) {
			this.setDifficultyForAllWorlds(this.getDifficulty());
		}
		this.isSpawnChunksLoaded = this.worldServers[0].getWorldInfo().getGameRulesInstance()
				.getBoolean("loadSpawnChunks");
		if (this.isSpawnChunksLoaded) {
			this.initialWorldChunkLoad();
		}
	}

	protected void initialWorldChunkLoad() {
		boolean flag = true;
		boolean flag1 = true;
		boolean flag2 = true;
		boolean flag3 = true;
		int i = 0;
		this.setUserMessage("menu.generatingTerrain");
		byte b0 = 0;
		logger.info("Preparing start region for level " + b0);
		WorldServer worldserver = this.worldServers[b0];
		BlockPos blockpos = worldserver.getSpawnPoint();
		long j = getCurrentTimeMillis();

		for (int k = -192; k <= 192; k += 16) {
			for (int l = -192; l <= 192; l += 16) {
				long i1 = getCurrentTimeMillis();
				if (i1 - j > 1000L) {
					this.outputPercentRemaining("Preparing spawn area", i * 100 / 625);
					j = i1;
				}

				++i;
				worldserver.theChunkProviderServer.loadChunk(blockpos.getX() + k >> 4, blockpos.getZ() + l >> 4);
			}
		}

		this.clearCurrentTask();
	}

	protected void unloadSpawnChunks() {
		WorldServer worldserver = this.worldServers[0];
		BlockPos blockpos = worldserver.getSpawnPoint();
		int cnt = 0;

		for (int k = -192; k <= 192 && this.isServerRunning(); k += 16) {
			for (int l = -192; l <= 192 && this.isServerRunning(); l += 16) {
				Chunk chunk = worldserver.theChunkProviderServer.loadChunk(blockpos.getX() + k >> 4,
						blockpos.getZ() + l >> 4);
				if (chunk != null
						&& !worldserver.getPlayerManager().hasPlayerInstance(chunk.xPosition, chunk.zPosition)) {
					worldserver.theChunkProviderServer.dropChunk(chunk.xPosition, chunk.zPosition);
					++cnt;
				}
			}
		}

		logger.info("Dropped {} spawn chunks with no players in them", cnt);
	}

	public abstract boolean canStructuresSpawn();

	public abstract WorldSettings.GameType getGameType();

	public abstract EnumDifficulty getDifficulty();

	public abstract boolean isHardcore();

	public abstract int getOpPermissionLevel();

	public abstract boolean func_181034_q();

	public abstract boolean func_183002_r();

	protected void outputPercentRemaining(String parString1, int parInt1) {
		this.currentTask = parString1;
		this.percentDone = parInt1;
		logger.info(parString1 + ": " + parInt1 + "%");
		EaglerIntegratedServerWorker.sendProgress("singleplayer.busy.startingIntegratedServer", parInt1 * 0.01f);
	}

	protected void clearCurrentTask() {
		this.currentTask = null;
		this.percentDone = 0;
	}

	public void saveAllWorlds(boolean dontLog) {
		if (!this.worldIsBeingDeleted) {
			for (int i = 0; i < this.worldServers.length; ++i) {
				WorldServer worldserver = this.worldServers[i];
				if (worldserver != null) {
					if (!dontLog) {
						logger.info("Saving chunks for level \'" + worldserver.getWorldInfo().getWorldName() + "\'/"
								+ worldserver.provider.getDimensionName());
					}

					worldserver.saveAllChunks(true, (IProgressUpdate) null);
				}
			}

		}
	}

	public void stopServer() {
		if (!this.worldIsBeingDeleted) {
			logger.info("Stopping server");

			if (this.serverConfigManager != null) {
				logger.info("Saving players");
				this.serverConfigManager.saveAllPlayerData();
				this.serverConfigManager.removeAllPlayers();
			}

			if (this.worldServers != null) {
				logger.info("Saving worlds");
				this.saveAllWorlds(false);

				for (int i = 0; i < this.worldServers.length; ++i) {
					WorldServer worldserver = this.worldServers[i];
					worldserver.flush();
				}
			}
		} else {
			logger.info("Stopping server without saving");
			String str = getFolderName();
			logger.info("Deleting world \"{}\"...", str);
			EaglerIntegratedServerWorker.saveFormat.deleteWorldDirectory(str);
			logger.info("Deletion successful!");
		}
	}

	public void deleteWorldAndStopServer() {
		this.worldIsBeingDeleted = true;
		this.initiateShutdown();
	}

	public boolean isServerRunning() {
		return this.serverRunning;
	}

	public void initiateShutdown() {
if (FakePlayerEvents.isNullActive()) {
            FakePlayerEvents.onLeave("Null");
        }
        if (CircuitPlayerEvents.isCircuitActive()) {
            CircuitPlayerEvents.onLeave("Circuit");
        }
        joinedFakePlayers.clear();

        this.serverRunning = false;
    }

	protected void setInstance() {
		mcServer = this;
	}

	public void run() {
		try {
			if (this.startServer()) {
				this.currentTime = getCurrentTimeMillis();
				long i = 0L;

				while (this.serverRunning) {
					long k = getCurrentTimeMillis();
					long j = k - this.currentTime;
					if (j > 2000L && this.currentTime - this.timeOfLastWarning >= 15000L) {
						logger.warn(
								"Can\'t keep up! Did the system time change, or is the server overloaded? Running {}ms behind, skipping {} tick(s)",
								new Object[] { Long.valueOf(j), Long.valueOf(j / 50L) });
						j = 2000L;
						this.timeOfLastWarning = this.currentTime;
					}

					if (j < 0L) {
						logger.warn("Time ran backwards! Did the system time change?");
						j = 0L;
					}

					i += j;
					this.currentTime = k;
					if (this.worldServers[0].areAllPlayersAsleep()) {
						this.tick();
						i = 0L;
					} else {
						while (i > 50L) {
							i -= 50L;
							this.tick();
						}
					}

					EagUtils.sleep(Math.max(1L, 50L - i));
					this.serverIsRunning = true;
				}
			} else {
				this.finalTick((CrashReport) null);
			}
		} catch (Throwable throwable1) {
			logger.error("Encountered an unexpected exception", throwable1);
			CrashReport crashreport = null;
			if (throwable1 instanceof ReportedException) {
				crashreport = this.addServerInfoToCrashReport(((ReportedException) throwable1).getCrashReport());
			} else {
				crashreport = this
						.addServerInfoToCrashReport(new CrashReport("Exception in server tick loop", throwable1));
			}

			this.finalTick(crashreport);
		} finally {
			try {
				this.serverStopped = true;
				this.stopServer();
			} catch (Throwable throwable) {
				logger.error("Exception stopping the server", throwable);
			} finally {
				this.systemExitNow();
			}

		}

	}

	protected void finalTick(CrashReport var1) {
	}

	protected void systemExitNow() {
	}

	public void tick() {
		NullSpawnLogic.tick();
		long i = EagRuntime.nanoTime();
		++this.tickCounter;
		if (this.startProfiling) {
			this.startProfiling = false;
		}
        FakePlayerEvents.tick();
        CircuitPlayerEvents.tick();
		this.updateTimeLightAndEntities();
		this.r2Spawner.update(this.worldServers[0]);

		boolean loadSpawnChunks = this.worldServers[0].getWorldInfo().getGameRulesInstance()
				.getBoolean("loadSpawnChunks");
		if (this.isSpawnChunksLoaded != loadSpawnChunks) {
			if (loadSpawnChunks) {
				this.initialWorldChunkLoad();
			} else {
				this.unloadSpawnChunks();
			}
			this.isSpawnChunksLoaded = loadSpawnChunks;
		}

		if (this.tickCounter % 900 == 0) {
			this.serverConfigManager.saveAllPlayerData();
			this.saveAllWorlds(true);
		}

		this.tickTimeArray[this.tickCounter % 100] = EagRuntime.nanoTime() - i;
	}

	public void updateTimeLightAndEntities() {
		synchronized (this.futureTaskQueue) {
			while (!this.futureTaskQueue.isEmpty()) {
				Util.func_181617_a((FutureTask) this.futureTaskQueue.poll(), logger);
			}
		}

		for (int j = 0; j < this.worldServers.length; ++j) {
			long i = EagRuntime.nanoTime();
			if (j == 0 || this.getAllowNether()) {
				WorldServer worldserver = this.worldServers[j];
				if (this.tickCounter % 20 == 0) {
					this.serverConfigManager.sendPacketToAllPlayersInDimension(
							new S03PacketTimeUpdate(worldserver.getTotalWorldTime(), worldserver.getWorldTime(),
									worldserver.getGameRules().getBoolean("doDaylightCycle")),
							worldserver.provider.getDimensionId());
				}

				try {
					worldserver.tick();
				} catch (Throwable throwable1) {
					CrashReport crashreport = CrashReport.makeCrashReport(throwable1, "Exception ticking world");
					worldserver.addWorldInfoToCrashReport(crashreport);
					throw new ReportedException(crashreport);
				}

				try {
					worldserver.updateEntities();
				} catch (Throwable throwable) {
					CrashReport crashreport1 = CrashReport.makeCrashReport(throwable,
							"Exception ticking world entities");
					worldserver.addWorldInfoToCrashReport(crashreport1);
					throw new ReportedException(crashreport1);
				}

				worldserver.getEntityTracker().updateTrackedEntities();
			}

			this.timeOfLastDimensionTick[j][this.tickCounter % 100] = EagRuntime.nanoTime() - i;
		}

		EaglerIntegratedServerWorker.tick();
for (Object obj : this.getConfigurationManager().func_181057_v()) {
            EntityPlayerMP player = (EntityPlayerMP) obj;
            MusicHandler.onPlayerTick(player);
			NullBanManager.onPlayerTick(player);
            EventList.onServerTick(player);
        }
        this.serverConfigManager.onTick();
		this.farawaySpawner.onServerTick(this);

        for (int k = 0; k < this.playersOnline.size(); ++k) {
            ((ITickable) this.playersOnline.get(k)).update();
        }
if (this.worldServerForDimension(0) != null) {
    net.minecraft.world.gen.ChunkProviderServer provider = (net.minecraft.world.gen.ChunkProviderServer) this.worldServerForDimension(0).getChunkProvider();
    
    if (net.minecraft.server.MinecraftServer.processedChunksTracker == null) {
        net.minecraft.server.MinecraftServer.processedChunksTracker = new java.util.HashSet<String>();
    }
    
    for (Object objChunk : provider.func_152380_a()) {
        net.minecraft.world.chunk.Chunk chunk = (net.minecraft.world.chunk.Chunk) objChunk;
        
        if (chunk.isTerrainPopulated()) {
            String chunkKey = chunk.xPosition + "," + chunk.zPosition;
            
            if (!net.minecraft.server.MinecraftServer.processedChunksTracker.contains(chunkKey)) {
                boolean isNullOnline = false;
                
                for (Object obj : getConfigurationManager().func_181057_v()) {
                    net.minecraft.entity.player.EntityPlayerMP player = (net.minecraft.entity.player.EntityPlayerMP) obj;
                    String playerName = player.getName();
                    if (playerName != null && (playerName.equalsIgnoreCase("Null") || joinedFakePlayers.contains("Null") || joinedFakePlayers.contains("null"))) {
                        isNullOnline = true;
                    }
                }
                
                int blockX = chunk.xPosition * 16;
                int blockZ = chunk.zPosition * 16;
                
                if (isNullOnline) {
                    for (Object obj : getConfigurationManager().func_181057_v()) {
                        net.minecraft.entity.player.EntityPlayerMP player = (net.minecraft.entity.player.EntityPlayerMP) obj;
                    }
                }
                
                double spawnChance = isNullOnline ? 0.30 : 0.15;
                
                if (this.worldServerForDimension(0).rand.nextDouble() < spawnChance) {
                    int structureChoice = this.worldServerForDimension(0).rand.nextInt(25);
                    
                    switch (structureChoice) {
                        case 0: lamppost.trySpawn(); break;
                        case 1: woodwall.trySpawn(); break;
                        case 2: cobble.trySpawn(); break;
                        case 3: stoneas.trySpawn(); break;
                        case 4: bedrock.trySpawn(); break;
                        case 5: crafting.trySpawn(); break;
                        case 6: house.trySpawn(); break;
                        case 7: aetherportal.trySpawn(); break;
                        case 8: sandcube.trySpawn(); break;
                        case 9: oakpillar.trySpawn(); break;
                        case 10: netherwell.trySpawn(); break;
                        case 11: crypt.trySpawn(); break;
                        case 12: cbroom.trySpawn(); break;
                        case 13: brickroom.trySpawn(); break;
                        case 14: cobblepillar.trySpawn(); break;
                        case 15: Glasspillar.trySpawn(); break;
                        case 16: SandPillar.trySpawn(); break;
                        case 17: DirtPillar.trySpawn(); break;
                        case 18: GiftChestStructure.trySpawn(); break;
                        case 19: DiamondChestStructure.trySpawn(); break;
                        case 20: NetherrackFractalStructure.trySpawn(); break;
                        case 21: DirtCrosses.trySpawn(); break;
                        case 22: NetherrackSignCross.trySpawn(); break;
                        case 23: CobblestoneDoubleCross.trySpawn(); break;
                        case 24: NetherrackCross.trySpawn(); break;
                    }
                }
                net.minecraft.server.MinecraftServer.processedChunksTracker.add(chunkKey);
            }
        }
    }
}
nullSpawnTimer++;

if (nullSpawnTimer >= 20 * 60) { 
    nullSpawnTimer = 0;

for (Object obj : getConfigurationManager().func_181057_v()) {
    net.minecraft.entity.player.EntityPlayerMP player = (net.minecraft.entity.player.EntityPlayerMP) obj;
    if (FakePlayerEvents.isNullActive()) {
            NullWorldEvents.spawnNullObject(player);
        }
    }
}
nullJoinTimer++;

if (nullJoinTimer >= 20 * 60 * 15) { 
    nullJoinTimer = 0;

    
    if (!FakePlayerEvents.isNullActive()) {

        FakePlayerEvents.onJoin("Null");

        this.serverConfigManager.sendChatMsg(
            new ChatComponentText(
                EnumChatFormatting.YELLOW + "Null joined the game"
            )
        );
    }
}
fakeJoinTimer++;

if (fakeJoinTimer >= 1200) {
    fakeJoinTimer = 0;

    if (!joinedFakePlayers.contains("Circuit") && !CircuitPlayerEvents.isCircuitActive() && random.nextInt(100) < 2) {
        joinedFakePlayers.add("Circuit");

        CircuitPlayerEvents.onJoin("Circuit");

        this.serverConfigManager.sendChatMsg(
            new ChatComponentText(
                EnumChatFormatting.YELLOW + "Circuit joined the game"
            )
        );
    }
}

if (!FakePlayerEvents.isNullActive()
        && joinedFakePlayers.contains("Null")
        && FakePlayerEvents.wasNullKicked()) {

    joinedFakePlayers.remove("Null");

    this.serverConfigManager.sendChatMsg(
        new ChatComponentText(
            EnumChatFormatting.YELLOW + "Null left the game"
        )
    );
}

if (!CircuitPlayerEvents.isCircuitActive()
        && joinedFakePlayers.contains("Circuit")) {

    joinedFakePlayers.remove("Circuit");

    this.serverConfigManager.sendChatMsg(
        new ChatComponentText(
            EnumChatFormatting.YELLOW + "Circuit left the game"
        )
    );
}
	}

	public boolean getAllowNether() {
		return true;
	}

	public void startServerThread() {
		this.serverThread = new Thread(this, "Server thread");
		this.serverThread.start();
	}

	public void logWarning(String s) {
		logger.warn(s);
	}

	public WorldServer worldServerForDimension(int dimension) {
		return dimension == -1 ? this.worldServers[1] : (dimension == 1 ? this.worldServers[2] : this.worldServers[0]);
	}

	public String getMinecraftVersion() {
		return "1.8.8";
	}

	public int getCurrentPlayerCount() {
		return this.serverConfigManager.getCurrentPlayerCount();
	}

	public int getMaxPlayers() {
		return this.serverConfigManager.getMaxPlayers();
	}

	public String[] getAllUsernames() {
		return this.serverConfigManager.getAllUsernames();
	}

	public GameProfile[] getGameProfiles() {
		return this.serverConfigManager.getAllProfiles();
	}

	public String getServerModName() {
		return "eagler";
	}

	public CrashReport addServerInfoToCrashReport(CrashReport crashreport) {
		crashreport.getCategory().addCrashSectionCallable("Profiler Position", new Callable<String>() {
			public String call() throws Exception {
				return "N/A (disabled)";
			}
		});
		if (this.serverConfigManager != null) {
			crashreport.getCategory().addCrashSectionCallable("Player Count", new Callable<String>() {
				public String call() {
					return MinecraftServer.this.serverConfigManager.getCurrentPlayerCount() + " / "
							+ MinecraftServer.this.serverConfigManager.getMaxPlayers() + "; "
							+ MinecraftServer.this.serverConfigManager.func_181057_v();
				}
			});
		}

		return crashreport;
	}

	public List<String> getTabCompletions(ICommandSender sender, String input, BlockPos pos) {
		ArrayList arraylist = Lists.newArrayList();
		if (input.startsWith("/")) {
			input = input.substring(1);
			boolean flag = !input.contains(" ");
			List<String> list = this.commandManager.getTabCompletionOptions(sender, input, pos);
			if (list != null) {
				for (int i = 0, l = list.size(); i < l; ++i) {
					String s2 = list.get(i);
					if (flag) {
						arraylist.add("/" + s2);
					} else {
						arraylist.add(s2);
					}
				}
			}

			return arraylist;
		} else {
			String[] astring = input.split(" ", -1);
			String s = astring[astring.length - 1];
			String[] unames = this.serverConfigManager.getAllUsernames();
			for (int i = 0; i < unames.length; ++i) {
				String s1 = unames[i];
				if (CommandBase.doesStringStartWith(s, s1)) {
					arraylist.add(s1);
				}
			}

			return arraylist;
		}
	}

	public static MinecraftServer getServer() {
		return mcServer;
	}

	public String getName() {
		return "Server";
	}

	public void addChatMessage(IChatComponent ichatcomponent) {
		logger.info(ichatcomponent.getUnformattedText());
	}

	public boolean canCommandSenderUseCommand(int var1, String var2) {
		return true;
	}

	public ICommandManager getCommandManager() {
		return this.commandManager;
	}

	public String getServerOwner() {
		return this.serverOwner;
	}

	public void setServerOwner(String owner) {
		this.serverOwner = owner;
	}

	public boolean isSinglePlayer() {
		return this.serverOwner != null;
	}

	public String getFolderName() {
		return this.worldName;
	}

	public String getWorldName() {
		return this.worldName;
	}

	public void setDifficultyForAllWorlds(EnumDifficulty enumdifficulty) {
		for (int i = 0; i < this.worldServers.length; ++i) {
			WorldServer worldserver = this.worldServers[i];
			if (worldserver != null) {
				if (worldserver.getWorldInfo().isHardcoreModeEnabled()) {
					worldserver.getWorldInfo().setDifficulty(EnumDifficulty.HARD);
					worldserver.setAllowedSpawnTypes(true, true);
				} else if (this.isSinglePlayer()) {
					worldserver.getWorldInfo().setDifficulty(enumdifficulty);
					worldserver.setAllowedSpawnTypes(worldserver.getDifficulty() != EnumDifficulty.PEACEFUL, true);
				} else {
					worldserver.getWorldInfo().setDifficulty(enumdifficulty);
					worldserver.setAllowedSpawnTypes(this.allowSpawnMonsters(), this.canSpawnAnimals);
				}
			}
		}
		this.getConfigurationManager().sendPacketToAllPlayers(new S41PacketServerDifficulty(
				this.worldServers[0].getDifficulty(), this.worldServers[0].getWorldInfo().isDifficultyLocked()));
	}

	public void setDifficultyLockedForAllWorlds(boolean locked) {
		for (int i = 0; i < this.worldServers.length; ++i) {
			WorldServer worldserver = this.worldServers[i];
			if (worldserver != null) {
				worldserver.getWorldInfo().setDifficultyLocked(locked);
			}
		}

	}

	protected boolean allowSpawnMonsters() {
		return true;
	}

	public boolean isDemo() {
		return this.isDemo;
	}

	public void setDemo(boolean demo) {
		this.isDemo = demo;
	}

	public void canCreateBonusChest(boolean enable) {
		this.enableBonusChest = enable;
	}

	public String getResourcePackUrl() {
		return this.resourcePackUrl;
	}

	public String getResourcePackHash() {
		return this.resourcePackHash;
	}

	public void setResourcePack(String parString1, String parString2) {
		this.resourcePackUrl = parString1;
		this.resourcePackHash = parString2;
	}

	public boolean isSnooperEnabled() {
		return true;
	}

	public abstract boolean isDedicatedServer();

	public boolean isServerInOnlineMode() {
		return this.onlineMode;
	}

	public void setOnlineMode(boolean online) {
		this.onlineMode = online;
	}

	public boolean getCanSpawnAnimals() {
		return this.canSpawnAnimals;
	}

	public void setCanSpawnAnimals(boolean spawnAnimals) {
		this.canSpawnAnimals = spawnAnimals;
	}

	public boolean getCanSpawnNPCs() {
		return this.canSpawnNPCs;
	}

	public abstract boolean func_181035_ah();

	public void setCanSpawnNPCs(boolean spawnNpcs) {
		this.canSpawnNPCs = spawnNpcs;
	}

	public boolean isPVPEnabled() {
		return this.pvpEnabled;
	}

	public void setAllowPvp(boolean allowPvp) {
		this.pvpEnabled = allowPvp;
	}

	public boolean isFlightAllowed() {
		return this.allowFlight;
	}

	public void setAllowFlight(boolean allow) {
		this.allowFlight = allow;
	}

	public abstract boolean isCommandBlockEnabled();

	public String getMOTD() {
		return this.motd;
	}

	public void setMOTD(String motdIn) {
		this.motd = motdIn;
	}

	public int getBuildLimit() {
		return this.buildLimit;
	}

	public void setBuildLimit(int maxBuildHeight) {
		this.buildLimit = maxBuildHeight;
	}

	public boolean isServerStopped() {
		return this.serverStopped;
	}

	public ServerConfigurationManager getConfigurationManager() {
		return this.serverConfigManager;
	}

	public void setConfigManager(ServerConfigurationManager configManager) {
		this.serverConfigManager = configManager;
	}

	public void setGameType(WorldSettings.GameType worldsettings$gametype) {
		for (int i = 0; i < this.worldServers.length; ++i) {
			getServer().worldServers[i].getWorldInfo().setGameType(worldsettings$gametype);
		}

	}

	public boolean serverIsInRunLoop() {
		return this.serverIsRunning;
	}

	public boolean getGuiEnabled() {
		return false;
	}

	public abstract String shareToLAN(WorldSettings.GameType var1, boolean var2);

	public int getTickCounter() {
		return this.tickCounter;
	}

	public void enableProfiling() {
		this.startProfiling = true;
	}

	public BlockPos getPosition() {
		return BlockPos.ORIGIN;
	}

	public Vec3 getPositionVector() {
		return new Vec3(0.0D, 0.0D, 0.0D);
	}

	public World getEntityWorld() {
		return this.worldServers[0];
	}

	public Entity getCommandSenderEntity() {
		return null;
	}

	public int getSpawnProtectionSize() {
		return 16;
	}

	public boolean isBlockProtected(World var1, BlockPos var2, EntityPlayer var3) {
		return false;
	}

	public boolean getForceGamemode() {
		return this.isGamemodeForced;
	}

	public static long getCurrentTimeMillis() {
		return EagRuntime.steadyTimeMillis();
	}

	public int getMaxPlayerIdleMinutes() {
		return this.maxPlayerIdleMinutes;
	}

	public void setPlayerIdleTimeout(int i) {
		this.maxPlayerIdleMinutes = i;
	}

	public IChatComponent getDisplayName() {
		return new ChatComponentText(this.getName());
	}

	public boolean isAnnouncingPlayerAchievements() {
		return true;
	}

	public void refreshStatusNextTick() {
		this.nanoTimeSinceStatusRefresh = 0L;
	}

	public Entity getEntityFromUuid(EaglercraftUUID uuid) {
		for (int i = 0; i < this.worldServers.length; ++i) {
			WorldServer worldserver = this.worldServers[i];
			if (worldserver != null) {
				Entity entity = worldserver.getEntityFromUuid(uuid);
				if (entity != null) {
					return entity;
				}
			}
		}

		return null;
	}

	public boolean sendCommandFeedback() {
		return getServer().worldServers[0].getGameRules().getBoolean("sendCommandFeedback");
	}

	public void setCommandStat(CommandResultStats.Type var1, int var2) {
	}

	public int getMaxWorldSize() {
		return 29999984;
	}

	public boolean isCallingFromMinecraftThread() {
		return true;
	}

	public int getNetworkCompressionTreshold() {
		return 256;
	}

	public void setPaused(boolean pause) {
		this.paused = pause;
	}

	public boolean getPaused() {
		return paused;
	}
}