import { reactive, computed } from 'vue'

const state = reactive({
  currentUser: null,
  currentSong: null,
  playlist: [],
  currentIndex: -1,
  isPlaying: false,
  currentTime: 0,
  duration: 0,
  volume: 0.7,
  playMode: 'list',
  isShowPlayer: false
})

const getters = {
  currentUser: computed(() => state.currentUser),
  currentSong: computed(() => state.currentSong),
  playlist: computed(() => state.playlist),
  currentIndex: computed(() => state.currentIndex),
  isPlaying: computed(() => state.isPlaying),
  currentTime: computed(() => state.currentTime),
  duration: computed(() => state.duration),
  volume: computed(() => state.volume),
  playMode: computed(() => state.playMode),
  isShowPlayer: computed(() => state.isShowPlayer),
  hasNext: computed(() => {
    if (state.playlist.length === 0) return false
    if (state.currentIndex < state.playlist.length - 1) return true
    if (state.playMode === 'list' && state.currentIndex === state.playlist.length - 1) return false
    return true
  }),
  hasPrev: computed(() => {
    if (state.playlist.length === 0) return false
    if (state.currentIndex > 0) return true
    if (state.playMode === 'list' && state.currentIndex === 0) return false
    return true
  })
}

const actions = {
  setCurrentUser(user) {
    state.currentUser = user
  },

  clearCurrentUser() {
    state.currentUser = null
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
  },

  setCurrentSong(song) {
    state.currentSong = song
    state.currentTime = 0
  },

  setPlaylist(playlist) {
    state.playlist = playlist
  },

  addToPlaylist(song) {
    const index = state.playlist.findIndex(s => s.id === song.id)
    if (index === -1) {
      state.playlist.push(song)
    }
  },

  removeFromPlaylist(songId) {
    const index = state.playlist.findIndex(s => s.id === songId)
    if (index !== -1) {
      if (index === state.currentIndex) {
        state.currentSong = null
        state.isPlaying = false
        state.currentIndex = -1
      } else if (index < state.currentIndex) {
        state.currentIndex--
      }
      state.playlist.splice(index, 1)
    }
  },

  clearPlaylist() {
    state.playlist = []
    state.currentSong = null
    state.isPlaying = false
    state.currentIndex = -1
  },

  playSong(song, playlist = null) {
    if (playlist) {
      state.playlist = playlist
    }
    
    const index = state.playlist.findIndex(s => s.id === song.id)
    if (index !== -1) {
      state.currentIndex = index
    } else {
      state.playlist.push(song)
      state.currentIndex = state.playlist.length - 1
    }
    
    state.currentSong = song
    state.isPlaying = true
    state.currentTime = 0
  },

  playNext() {
    if (state.playlist.length === 0) return

    if (state.playMode === 'random') {
      state.currentIndex = Math.floor(Math.random() * state.playlist.length)
    } else {
      if (state.currentIndex < state.playlist.length - 1) {
        state.currentIndex++
      } else if (state.playMode === 'loop') {
        state.currentIndex = 0
      } else {
        return
      }
    }

    state.currentSong = state.playlist[state.currentIndex]
    state.isPlaying = true
    state.currentTime = 0
  },

  playPrev() {
    if (state.playlist.length === 0) return

    if (state.playMode === 'random') {
      state.currentIndex = Math.floor(Math.random() * state.playlist.length)
    } else {
      if (state.currentIndex > 0) {
        state.currentIndex--
      } else if (state.playMode === 'loop') {
        state.currentIndex = state.playlist.length - 1
      } else {
        return
      }
    }

    state.currentSong = state.playlist[state.currentIndex]
    state.isPlaying = true
    state.currentTime = 0
  },

  togglePlay() {
    state.isPlaying = !state.isPlaying
  },

  setPlaying(isPlaying) {
    state.isPlaying = isPlaying
  },

  setCurrentTime(time) {
    state.currentTime = time
  },

  setDuration(duration) {
    state.duration = duration
  },

  setVolume(volume) {
    state.volume = volume
  },

  setPlayMode(mode) {
    state.playMode = mode
  },

  togglePlayMode() {
    const modes = ['list', 'loop', 'random']
    const currentIndex = modes.indexOf(state.playMode)
    const nextIndex = (currentIndex + 1) % modes.length
    state.playMode = modes[nextIndex]
    return state.playMode
  },

  toggleShowPlayer() {
    state.isShowPlayer = !state.isShowPlayer
  }
}

export default {
  state,
  getters,
  ...actions
}
