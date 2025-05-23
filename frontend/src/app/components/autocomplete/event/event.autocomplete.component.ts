import { Component, Input, OnInit } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { debounceTime, of, Subject, switchMap, tap } from 'rxjs';

@Component({
  selector: 'app-event-autocomplete',
  templateUrl: 'event.autocomplete.component.html',
  standalone: false,
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      multi: true,
      useExisting: EventAutocompleteComponent,
    },
  ],
})
export class EventAutocompleteComponent<T> implements OnInit, ControlValueAccessor {
  @Input() suggestions = (input: string) => of([]);
  @Input() formatModel = (model: T | null) => (model ? model.toString() : '');

  dataListId = `event-autocomplete-${Math.random().toString(36).substring(2)}`;
  inputText = '';
  valueCandidates = new Map<string, T>();
  checkValueNeedsToMatchSuggestion = true;
  inputChange = new Subject<string>();
  value: T | null = null;
  touched = false;
  disabled = false;

  ngOnInit(): void {
    this.inputChange
      .pipe(tap(this.checkIfInputMatchesCandidate.bind(this)), debounceTime(300), switchMap(this.suggestions))
      .subscribe({
        next: this.onReceiveSuggestions.bind(this),
        error: err => console.error('Autocomplete error', err),
      });
  }

  onChange = (_: any) => {};
  onTouched = () => {};

  writeValue(obj: any): void {
    this.setValue(obj as T);
  }

  registerOnChange(fn: any): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: any): void {
    this.onTouched = fn;
  }

  setDisabledState(disabled: boolean): void {
    this.disabled = disabled;
  }

  onBlur(): void {
    if (this.checkValueNeedsToMatchSuggestion) {
      this.inputText = this.formatModel(this.value);
    }
  }

  private checkIfInputMatchesCandidate(input: string): void {
    this.markAsTouched();
    if (input === '') {
      this.setValue(null);
    } else {
      const match = this.valueCandidates.get(input);
      if (match) {
        this.setValue(match);
      }
    }
  }

  private onReceiveSuggestions(results: T[]) {
    this.valueCandidates.clear();
    for (const item of results) {
      this.valueCandidates.set(this.formatModel(item), item);
    }
  }

  private setValue(newValue: T | null) {
    this.value = newValue;
    this.inputText = this.formatModel(newValue);
    this.onChange(newValue);
  }

  private markAsTouched() {
    if (!this.touched) {
      this.touched = true;
      this.onTouched();
    }
  }
}
