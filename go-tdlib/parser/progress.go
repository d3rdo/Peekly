package parser

import (
	"math"
	"sync"
)

// Progress describes the current parse operation. It is intentionally
// package-scoped because only one channel import can run at a time.
type Progress struct {
	Stage    string  `json:"stage"`
	Page     int     `json:"page"`
	Messages int     `json:"messages"`
	Fraction float64 `json:"fraction"`
}

var progressState struct {
	sync.RWMutex
	value Progress
}

func CurrentProgress() Progress {
	progressState.RLock()
	defer progressState.RUnlock()
	return progressState.value
}

func setProgress(value Progress) {
	progressState.Lock()
	progressState.value = value
	progressState.Unlock()
}

func SetProgressFetching(page int, messages int) {
	fraction := 0.04
	if page > 0 {
		// We cannot know the total number of preview pages in advance, so use
		// a smooth curve driven by the number of pages actually fetched.
		fraction += 0.86 * (1 - math.Exp(-0.55*float64(page)))
	}
	if fraction > 0.90 {
		fraction = 0.90
	}
	setProgress(Progress{
		Stage:    "fetching",
		Page:     page,
		Messages: messages,
		Fraction: fraction,
	})
}

func SetProgressParsed(messages int) {
	setProgress(Progress{
		Stage:    "parsed",
		Page:     CurrentProgress().Page,
		Messages: messages,
		Fraction: 0.94,
	})
}

func SetProgressError() {
	current := CurrentProgress()
	setProgress(Progress{
		Stage:    "error",
		Page:     current.Page,
		Messages: current.Messages,
		Fraction: 0,
	})
}
