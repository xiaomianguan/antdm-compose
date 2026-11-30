import { NavigationContainer } from '@react-navigation/native'
import { createNativeStackNavigator } from '@react-navigation/native-stack'
import { List, Provider, SearchBar } from '@ant-design/react-native'
import React from 'react'
import { ScrollView, StatusBar, View } from 'react-native'
import { GestureHandlerRootView } from 'react-native-gesture-handler'
import { SafeAreaProvider } from 'react-native-safe-area-context'
import { DemoEntry, OTHERS, UIBARS, UICONTROLS, UIVIEWS } from './src/demoList'

const Stack = createNativeStackNavigator()
const ALL = [...UIVIEWS, ...UICONTROLS, ...OTHERS, ...UIBARS]

const headerOptions = (title: string) => ({
  title,
  headerStyle: { backgroundColor: 'black' },
  headerTintColor: 'white',
})

function Home({ navigation }: any) {
  const [text, setText] = React.useState('')
  const regex = React.useMemo(() => {
    try {
      return new RegExp(text, 'i')
    } catch {
      return null
    }
  }, [text])
  const filter = (c: DemoEntry) => regex?.test(c.title) ?? true
  const sections: [string, DemoEntry[]][] = [
    ['UI Views', UIVIEWS.filter(filter)],
    ['UI Controls', UICONTROLS.filter(filter)],
    ['Others', OTHERS.filter(filter)],
    ['UI Bars', UIBARS.filter(filter)],
  ]
  return (
    <View style={{ flex: 1 }}>
      <SearchBar onChange={setText} />
      <ScrollView>
        {sections.map(([name, items]) => (
          <List key={name} renderHeader={() => name as any} style={{ marginTop: 0, marginBottom: 0 }}>
            {items.map((el) => (
              <List.Item
                key={el.title}
                thumb={el.icon}
                arrow="horizontal"
                onPress={() => navigation.navigate(el.title)}>
                {`${el.title} ${el.description}`}
              </List.Item>
            ))}
          </List>
        ))}
      </ScrollView>
    </View>
  )
}

export default function App() {
  return (
    <GestureHandlerRootView style={{ flex: 1 }}>
      <SafeAreaProvider>
        <StatusBar barStyle="light-content" backgroundColor="black" />
        <Provider>
          <NavigationContainer
            linking={{
              prefixes: ['antdshowcase://'],
              config: { screens: Object.fromEntries(ALL.map((c) => [c.title, c.title])) as any },
            }}>
            <Stack.Navigator initialRouteName="native">
              <Stack.Screen name="native" component={Home} options={headerOptions('Ant Design')} />
              {ALL.map((c) => (
                <Stack.Screen
                  key={c.title}
                  name={c.title}
                  component={c.module.default}
                  options={headerOptions(c.title)}
                />
              ))}
            </Stack.Navigator>
          </NavigationContainer>
        </Provider>
      </SafeAreaProvider>
    </GestureHandlerRootView>
  )
}
